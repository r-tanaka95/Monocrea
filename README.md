# User Management

ユーザーの検索・登録・更新・削除を行うアプリです。

- `mono-front` : フロントエンド (SvelteKit)
- `mono-back` : REST API (Quarkus + PostgreSQL)
- `mono-e2e` : E2Eテスト (Playwright)

## 必要なソフトウェア

- Git
- Java 21
- Node.js (LTS)
- pnpm
- Docker

Maven は `mono-back/mvnw` を使うのでインストールしなくても動きます。

## セットアップ

```sh
git clone <リポジトリのURL>
cd <リポジトリ>

cd mono-front
pnpm install
cd ../mono-e2e
pnpm install
pnpm exec playwright install
```

## 起動

1. DBを起動する (リポジトリのルートで実行)

   ```sh
   docker compose up -d
   ```

2. バックエンドを起動する

   ```sh
   cd mono-back
   ./mvnw quarkus:dev
   ```

   Windows の場合は `mvnw.cmd quarkus:dev`。
   起動時に Flyway で users テーブルが作成され、サンプルデータが30件入ります。

3. フロントエンドを起動する

   ```sh
   cd mono-front
   pnpm dev --open
   ```

   http://localhost:5173 を開くとユーザー検索画面が表示されます。

### json-server で動かす場合

```sh
cd mono-front
pnpm mock:api   # json-server (http://localhost:3000)
pnpm dev:mock   # 別のターミナルで実行
```

## API

| メソッド | パス | 内容 |
|---|---|---|
| GET | /users | 一覧・検索 |
| GET | /users/{id} | 1件取得 |
| POST | /users | 登録 |
| PUT | /users/{id} | 更新 |
| DELETE | /users/{id} | 削除 |

検索・ソート・ページネーションは json-server と同じパラメータを使います。

```
GET /users?name:contains=yama&_sort=-name&_page=1&_per_page=10
```

## テスト

### Integration Test

Docker が起動している必要があります (テスト用のDBは Quarkus が自動で起動します)。

```sh
cd mono-back
./mvnw verify
```

### E2Eテスト

DB を起動しておけば、バックエンドとフロントエンドはテスト実行時に自動で起動します。

```sh
cd mono-e2e
pnpm test          # 実行
pnpm test:debug    # デバッグ実行
pnpm report        # 結果を表示 (Trace Viewer で各ステップを確認できる)
```

## メモ

- Svelte Tutorial (Introduction 〜 Bindings) で書いたコードは `mono-front/src/routes/tutorial` にあります (http://localhost:5173/tutorial)。
