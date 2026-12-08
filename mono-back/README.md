# mono-back

json-server と同じ仕様の `/users` REST API（Quarkus）。API 仕様と全体の手順は [ルートの README](../README.md) を参照してください。

```sh
docker compose -f ../compose.yaml up -d   # PostgreSQL
./mvnw quarkus:dev                        # 開発モード (http://localhost:8080, Dev UI: http://localhost:8080/q/dev-ui)
./mvnw verify                             # 単体テスト + Integration Test（Docker が必要）
./mvnw package && java -jar target/quarkus-app/quarkus-run.jar   # 本番モードで起動
```

| 設定 | 環境変数 | 既定値 |
|---|---|---|
| DB URL | `DB_URL` | `jdbc:postgresql://localhost:5432/monocrea` |
| DB ユーザー / パスワード | `DB_USERNAME` / `DB_PASSWORD` | `monocrea` / `monocrea` |
| CORS 許可オリジン | `CORS_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` |

- Resource: `UserResource`（エンドポイント）
- Service: `UserService`（`@Transactional` によるトランザクション境界）
- Repository: `UserRepository`（Hibernate ORM with Panache）
- Flyway: `src/main/resources/db/migration`（スキーマ）、`db/seed`（dev モードのみのサンプルデータ）
