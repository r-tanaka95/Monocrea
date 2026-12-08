# User Management

ユーザーの検索・登録・更新・削除を行う Web アプリケーションです。
SvelteKit のフロントエンド、Quarkus の REST API、PostgreSQL で構成しています。

| ディレクトリ | 内容 | 主な技術 |
|---|---|---|
| [`mono-front/`](mono-front/) | フロントエンド（ユーザー検索画面・ユーザー詳細画面） | SvelteKit 3 / Svelte 5 / TypeScript |
| [`mono-back/`](mono-back/) | REST API（json-server と同じ仕様）と Integration Test | Quarkus 4 / Hibernate ORM Panache / Flyway / PostgreSQL / REST Assured |
| [`mono-e2e/`](mono-e2e/) | End to End Test | Playwright |
| [`compose.yaml`](compose.yaml) | PostgreSQL（Docker） | Docker Compose |

```
ブラウザ ──> mono-front (http://localhost:5173)
                 │  fetch
                 ├──> mono-back   (http://localhost:8080) ──> PostgreSQL (localhost:5432, Docker)
                 └──> json-server (http://localhost:3000)   ※バックエンド作成前のモック
```

---

## 1. 必要なソフトウェア

| ソフトウェア | 確認済みバージョン |
|---|---|
| Git | 2.43 |
| Java (Amazon Corretto) | 21 |
| Maven | 3.9 （各プロジェクトの `mvnw` を使えばインストール不要） |
| Node.js | 26 (LTS) |
| pnpm | 12 |
| Docker | 29（Docker Desktop または Docker Engine + Compose） |
| VS Code | 推奨拡張機能は [`.vscode/extensions.json`](.vscode/extensions.json) |

### Windows（Chocolatey）

管理者として起動したコマンドプロンプトで実行します（Chocolatey は https://chocolatey.org/install の手順でインストール）。

```bat
choco install -y git corretto21jdk maven docker-desktop vscode nodejs-lts pnpm
```

### macOS（Homebrew）

```sh
brew install git corretto@21 maven pnpm nodebrew
brew install --cask docker visual-studio-code
nodebrew setup && nodebrew install-binary <LTSバージョン> && nodebrew use <LTSバージョン>
```

### Linux（Ubuntu など、root 不要の例）

```sh
mkdir -p ~/.local/opt && cd ~/.local/opt
curl -fsSL https://corretto.aws/downloads/latest/amazon-corretto-21-x64-linux-jdk.tar.gz | tar xz
curl -fsSL https://nodejs.org/dist/v26.14.0/node-v26.14.0-linux-x64.tar.xz | tar xJ
# ~/.bashrc などで PATH を通す（JAVA_HOME と node の bin）
npm install -g pnpm
```

Docker は [公式手順](https://docs.docker.com/engine/install/) でインストールし、`sudo` なしで使えるようにします。

```sh
sudo usermod -aG docker $USER   # 実行後、一度ログアウト／ログインする
```

### VS Code 拡張機能

このリポジトリを VS Code で開くと推奨拡張機能のインストールが提案されます。手動で入れる場合:

```sh
code --install-extension dbaeumer.vscode-eslint
code --install-extension josevseb.google-java-format-for-vs-code
code --install-extension vscjava.vscode-lombok
code --install-extension mhutchie.git-graph
code --install-extension ms-playwright.playwright
code --install-extension ms-vscode.js-debug
code --install-extension svelte.svelte-vscode
code --install-extension redhat.vscode-quarkus
code --install-extension sonarsource.sonarlint-vscode
code --install-extension vscjava.vscode-java-pack
```

---

## 2. 取得と初期設定

```sh
git clone <このリポジトリのURL> Monocrea
cd Monocrea

cd mono-front && pnpm install && cd ..
cd mono-e2e   && pnpm install && pnpm exec playwright install chromium firefox && cd ..
```

> Linux で Playwright のブラウザ起動に必要なライブラリが足りない場合は `sudo pnpm exec playwright install-deps` を実行します。

---

## 3. アプリの起動

ターミナルを 3 つ使います（すべてリポジトリのルートから）。

### ① データベース（PostgreSQL）

```sh
docker compose up -d
```

DB `monocrea`、ユーザー／パスワード `monocrea` / `monocrea`、ポート `5432` で起動します。
テーブルは次の手順で Quarkus が Flyway で作成します。

### ② バックエンド（Quarkus, http://localhost:8080）

```sh
cd mono-back
./mvnw quarkus:dev        # Windows: mvnw.cmd quarkus:dev
```

起動時に Flyway が `users` テーブルを作成し（`db/migration`）、開発用のサンプルユーザー 30 件を登録します（`db/seed`、dev モードのみ）。
ソースを保存すると自動で再読み込みされます。

### ③ フロントエンド（SvelteKit, http://localhost:5173）

```sh
cd mono-front
pnpm dev --open
```

ブラウザで http://localhost:5173 が開きます。

| 画面 | URL |
|---|---|
| ユーザー検索（トップ `/` からも遷移） | `/users`（ユーザーID・ユーザー名で検索、列見出しクリックでソート、ページネーション） |
| ユーザー新規登録 | `/users/new` |
| ユーザー詳細（更新・削除） | `/users/{id}` |

### （参考）json-server で動かす場合

バックエンドの代わりに json-server（http://localhost:3000）を使います。Docker と Quarkus は不要です。

```sh
cd mono-front
pnpm mock:api     # ターミナル1: mock/db.seed.json をコピーして json-server を起動
pnpm dev:mock     # ターミナル2: API の向き先を http://localhost:3000 にして起動（.env.mock）
```

---

## 4. REST API 仕様

json-server v1 と同じ仕様なので、フロントエンドは向き先の URL を変えるだけで切り替えられます。

| メソッド | パス | 説明 | 成功時 |
|---|---|---|---|
| GET | `/users` | 一覧・検索 | 200 |
| GET | `/users/{id}` | 1 件取得 | 200 |
| POST | `/users` | 登録 `{"name","email"}` | 201（`Location` ヘッダー付き） |
| PUT | `/users/{id}` | 更新（name と email を置き換え） | 200 |
| PATCH | `/users/{id}` | 部分更新 | 200 |
| DELETE | `/users/{id}` | 削除（削除したユーザーを返す） | 200 |

ユーザー: `{"id": "1", "name": "Taro Yamada", "email": "taro.yamada@example.com"}`（`id` は json-server と同じく文字列）

**検索条件**（`項目[:演算子]=値`、項目は `id` / `name` / `email`）

| 例 | 意味 |
|---|---|
| `?id=3` | ID が 3 |
| `?name:contains=yama` | 名前に「yama」を含む（大文字小文字を区別しない） |
| `?email:startsWith=taro` / `?name:endsWith=da` | 前方一致 / 後方一致 |
| `?id:in=1,2,3` | いずれかに一致 |
| `?name:ne=x`, `?id:gt=10` など | `eq` `ne` `lt` `lte` `gt` `gte` も使用可 |

**ソート**: `?_sort=name`（昇順）、`?_sort=-name`（降順）、`?_sort=name,-id`（複数キー）

**ページネーション**: `?_page=2&_per_page=10`（`_per_page` の既定値は 10）。`_page` を付けると次の形式で返します（付けない場合は配列）。

```json
{ "first": 1, "prev": 1, "next": 3, "last": 5, "pages": 5, "items": 42, "data": [ ... ] }
```

**エラー**: 404 `{"error":"Not Found"}`、400 `{"error":"name is required"}` など（入力チェック: name 必須・100 文字以内、email 必須・メール形式）

例:

```sh
curl "http://localhost:8080/users?name:contains=ya&_sort=-name&_page=1&_per_page=5"
curl -X POST http://localhost:8080/users -H 'Content-Type: application/json' -d '{"name":"Jiro","email":"jiro@example.com"}'
```

---

## 5. テスト

### Integration Test（mono-back）

REST Assured で REST API をテストします。テスト用の PostgreSQL は Quarkus Dev Services が Docker で自動起動します（`compose.yaml` の DB は使いません）。

```sh
cd mono-back
./mvnw verify      # 単体テスト → パッケージ作成 → @QuarkusIntegrationTest
```

- `UserResourceTest`（`@QuarkusTest`）: アプリと同じプロセスで API をテスト
- `UserResourceIT`（`@QuarkusIntegrationTest`）: 同じテストを、ビルドした jar を別プロセスで起動してテスト
- `UserSearchCriteriaTest`: 検索条件の変換の単体テスト

### End to End Test（mono-e2e）

Playwright でブラウザを操作し、CRUD を確認します（Chromium と Firefox）。
DB（`docker compose up -d`）を起動しておけば、バックエンドとフロントエンドはテストが自動で起動します（起動済みならそれを使います）。

```sh
cd mono-e2e
pnpm test            # Quarkus バックエンドに対して実行
pnpm test:mock       # json-server に対して実行
pnpm test:ui         # UI モード（各ステップを見ながら実行）
pnpm test:debug      # デバッグ実行（Playwright Inspector）
pnpm report          # HTML レポートを開く（各テストの Trace を表示可能）
```

**Trace Viewer**: すべてのテストでトレースを記録しています（`trace: 'on'`）。

```sh
pnpm exec playwright show-trace test-results/<テスト名>/trace.zip
```

VS Code の Playwright 拡張機能（Testing ビュー）からも実行・デバッグでき、「Show trace viewer」にチェックを入れると実行後に Trace Viewer が開きます。

| テスト | 内容 |
|---|---|
| `tests/user-crud.spec.ts` | 登録（Create）・検索と詳細表示（Read）・更新（Update）・削除（Delete）、削除のキャンセル |
| `tests/user-search.spec.ts` | ソート、ページネーション、入力チェック、存在しない ID の 404 |

---

## 6. 品質チェック

```sh
cd mono-front && pnpm check && pnpm lint && pnpm build
cd mono-e2e && pnpm typecheck
```

## 7. 構成（主なファイル）

```
compose.yaml                         PostgreSQL
mono-front/
  src/lib/api.ts                     REST API クライアント（Fetch API）
  src/lib/components/UserForm.svelte 登録・更新フォーム
  src/routes/users/+page.(ts|svelte) ユーザー検索画面（load で取得、URL に検索条件を保持）
  src/routes/users/new/              ユーザー新規登録
  src/routes/users/[id]/             ユーザー詳細（更新・削除）
  src/routes/tutorial/               Svelte Tutorial の演習（Introduction〜Bindings、/tutorial）
  mock/db.seed.json                  json-server の初期データ
mono-back/
  src/main/resources/db/migration/   Flyway マイグレーション（users テーブル）
  src/main/resources/db/seed/        開発用サンプルデータ（dev モードのみ）
  src/main/java/jp/co/monocrea/user/
    UserResource.java                REST API エンドポイント（Resource）
    UserService.java                 トランザクション境界（Service, @Transactional）
    UserRepository.java              DB アクセス（Repository, Panache）
    UserSearchCriteria.java          json-server 形式の検索条件 → HQL
  src/test/java/jp/co/monocrea/user/ Integration Test（REST Assured）
mono-e2e/
  playwright.config.ts               テスト対象サーバーの起動設定
  support/fixtures.ts                テストデータ作成・後片付け
  tests/                             E2E テスト
```
