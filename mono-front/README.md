# mono-front

ユーザー検索・詳細画面のフロントエンド（SvelteKit）。セットアップと全体の手順は [ルートの README](../README.md) を参照してください。

```sh
pnpm install
pnpm dev          # API: Quarkus (http://localhost:8080)
pnpm mock:api     # json-server を起動 (http://localhost:3000)
pnpm dev:mock     # API: json-server (http://localhost:3000, .env.mock)
pnpm check        # 型チェック
pnpm lint         # Prettier + ESLint
pnpm build
```

API の向き先は環境変数 `VITE_API_BASE_URL` で変更できます（既定値 `http://localhost:8080`）。
