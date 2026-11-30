# java-stdlib-webapi

Javaの初学者向けに、JDKに含まれる機能のみでWeb APIの作成と呼び出しを学ぶサンプルです。
MavenやGradleなどのビルドツール、外部ライブラリは使用しません。

## 必要な環境

- JDK 21以降を推奨します(JREではなくJDKが必要です)
- `ApiClient.java` の実行にはインターネット接続が必要です

```bash
java -version
```

## ファイル構成

| ファイル | 内容 | 使用する主なAPI |
|---|---|---|
| `TimeApi.java` | 現在時刻を返すAPI | `com.sun.net.httpserver` |
| `TodoApi.java` | TODOの取得と追加を行うAPI | `com.sun.net.httpserver` |
| `ApiClient.java` | 公開APIを呼び出すクライアント | `java.net.http` |

推奨する学習順は、`TimeApi.java`、`TodoApi.java`、`ApiClient.java` の順です。

## 実行方法

各ファイルは、コンパイル操作なしで直接実行できます。

`TimeApi.java` と `TodoApi.java` はどちらもポート8080を使用するため、同時には起動できません。
サーバーは `Ctrl + C` で停止します。起動したPCからのみ接続できます。

以下の `curl` の例は、macOSとLinuxを想定しています。

### 1. TimeApi

```bash
java TimeApi.java
```

別のターミナルから呼び出します。

```bash
curl http://localhost:8080/time
```

応答例:

```json
{"timestamp": "2026-11-30T12:57:17.441437439+09:00"}
```

- 時刻は、サーバーを実行しているPCのタイムゾーンに従います
- 秒未満の桁数は実行環境により異なります
- GET以外のメソッドには `405` を返します

### 2. TodoApi

```bash
java TodoApi.java
```

| メソッドとパス | 内容 | 成功時 |
|---|---|---|
| `GET /todos` | 一覧を取得する | 200 |
| `GET /todos/{番号}` | 1件を取得する | 200 |
| `POST /todos` | 追加する(本文はタイトルの文字列) | 201 |

```bash
curl http://localhost:8080/todos
curl http://localhost:8080/todos/1
curl -X POST --data-binary "宿題" http://localhost:8080/todos
```

| ステータス | 発生する条件 |
|---|---|
| 400 | 番号が数値でない、またはタイトルが空 |
| 404 | 対象が存在しない |
| 405 | 対応していないメソッド |

データはメモリ上に保持するため、サーバーを停止すると追加した内容は消えます。

### 3. ApiClient

```bash
java ApiClient.java
```

[JSONPlaceholder](https://jsonplaceholder.typicode.com/) に対してGETとPOSTを実行し、ステータスコードと本文を表示します。
POSTの内容は実際には保存されません。

自作のAPIを呼び出す場合は、`TodoApi.java` を起動したうえで、GETのURLを `http://localhost:8080/todos/1` に変更してください。
POSTの宛先は、必要に応じて `http://localhost:8080/todos` に変更します。
`TodoApi.java` は本文をそのままタイトルとして扱うため、送信する本文もプレーンテキストにしてください。

## 練習課題

1. `TimeApi.java` の時刻を秒単位にする
2. `TimeApi.java` に日付のみを返す `/date` を追加する
3. `TodoApi.java` に `DELETE /todos/{番号}` を追加する
   - 現在はリストの位置を番号にしているため、削除すると後続の番号がずれます。`Map<Integer, String>` と採番用の変数への置き換えを検討してください
4. `ApiClient.java` で、ステータスコードに応じて表示を切り替える

## 注意事項

学習用のサンプルです。認証、データの永続化、本格的な入力検証は含まないため、本番環境では使用しないでください。
