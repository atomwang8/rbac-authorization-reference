# RBAC 權限參考專案

SAML 登入**之後**發生什麼事的完整範例：把 assertion 裡的群組屬性
轉成角色、權限與情境式授權決策，前端 Vue 依角色顯示不同畫面。

與 [saml-sso-reference](https://github.com/atomwang8/saml-sso-reference)
是一組：那邊處理認證（你是誰），這邊處理授權（你能做什麼）。

**技術棧：** Vue 3 + Vite 前端、Java 21 + Spring Boot 4 後端、
Spring Security method authorization。

## 執行（demo 模式，模擬 IdP）

```bash
cd backend && mvn spring-boot:run        # 後端 :8080
cd frontend && npm install && npm run dev  # 前端 :5173
```

開 http://localhost:5173 選一個身分登入，比較差異：

- **Agent**：只看得到自己的案件，能建案送審，不能核准
- **Underwriter**：台北分行審核佇列，高額案件擋下
- **Senior Underwriter**：跨分行、高額可核
- **Claims**：只有理賠工作區，保單案件對他不存在
- **Auditor**：全部唯讀，加決策稽核紀錄
- **Admin**：角色目錄與稽核，**沒有**任何業務權限
- **Agent+Underwriter 雙帽**：自己送的案自己還是不能核（職責分離）

每列的 **Why?** 會顯示後端的可解釋決策理由。

完整畫面截圖與 5 分鐘操作導覽請見 [`docs/demo.md`](docs/demo.md)。

> Demo 模式用 `X-Demo-User` header 模擬 IdP，任何人都能冒充。
> 僅供學習，禁止對外暴露。

## 真 SAML 模式（Keycloak）

```bash
docker compose up -d
# 依 docs/saml-integration.md 建 realm、SAML client、群組與使用者
cd frontend && npm install && npm run build
cd ../backend && mvn spring-boot:run -Dspring-boot.run.profiles=saml
```

SAML 模式驗證真 assertion，群組屬性走跟 demo 完全相同的
mapper 與授權程式碼。

## 授權模型

1. IdP 主張群組成員身分，應用程式把已知群組對映到角色，未知群組什麼都不給（預設拒絕）
2. 角色是權限的集合；檢查永遠寫權限（`POLICY_APPROVE`），不寫角色
3. 情境規則補上 RBAC 不夠的部分：擁有者範圍、分行範圍、金額門檻、案件狀態、maker-checker 職責分離，集中在一個可解釋的決策點
4. 每個決策都寫稽核，允許與拒絕都記，附理由
5. 前端依權限產生選單，案件清單在後端過濾；藏按鈕是呈現，後端檢查才是控制

## 測試

```bash
cd backend && mvn test
```

## 範圍與限制

合成資料、記憶體儲存的參考實作。展示的是授權設計，不是生產環境
強化：無資料庫、CSRF 為 demo 簡化而關閉（程式碼有註明）、demo
模式禁止對外。改用前先讀 `docs/pitfalls.md`。

## 授權

MIT，見 [LICENSE](LICENSE)。
