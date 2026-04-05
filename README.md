# Java 21 + Maven 練習プロジェクト

Docker上で動作するCalculator（電卓）アプリケーション。Java 21 と Maven の学習用。

## 必要なもの

- Docker CLI + Colima（`brew install docker docker-compose colima`）

## プロジェクト構成

```
src/main/java/com/example/calculator/
├── App.java              # メインクラス
├── Calculator.java       # 計算エンジン
└── operation/
    ├── Operation.java    # インターフェース
    ├── AddOperation.java
    ├── SubtractOperation.java
    ├── MultiplyOperation.java
    └── DivideOperation.java
```

## 使い方

### 1. Colima を起動

```bash
colima start
```

### 2. 開発コンテナで作業する

```bash
docker compose run --rm dev bash
```

コンテナ内で以下のコマンドが使えます:

```bash
mvn compile       # コンパイル
mvn test          # テスト実行
mvn package       # JARビルド
java -jar target/calculator-1.0-SNAPSHOT.jar  # 実行
```

### 3. アプリをビルドして実行する（本番イメージ）

```bash
docker compose up app --build
```

## Maven ビルドライフサイクル

| フェーズ    | コマンド        | 説明                         |
|------------|----------------|------------------------------|
| compile    | `mvn compile`  | ソースコードをコンパイル        |
| test       | `mvn test`     | テストを実行                   |
| package    | `mvn package`  | JARファイルを生成              |
| clean      | `mvn clean`    | target/ を削除                |

## 拡張アイデア

- 新しい演算（べき乗、剰余）を追加してみる
- `Scanner` を使って対話式にしてみる
- ログ出力を追加してみる（SLF4J + Logback）
