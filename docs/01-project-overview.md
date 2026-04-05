# プロジェクト概要

## 目的

Docker コンテナ上で Java 21 + Maven を使った開発環境を構築し、Java の練習を行うためのプロジェクト。

## 技術スタック

| 技術 | バージョン | 用途 |
|------|-----------|------|
| Java | 21 (Eclipse Temurin) | プログラミング言語 |
| Maven | 3.9 | ビルドツール・依存関係管理 |
| JUnit | 5.11.4 | テストフレームワーク |
| Docker | 29.x | コンテナ実行環境 |
| Colima | 0.10.x | macOS用Dockerランタイム |

## プロジェクト構成

```
java_tutorial/
├── docs/                          # ドキュメント（このディレクトリ）
├── src/
│   ├── main/java/com/example/calculator/
│   │   ├── App.java              # エントリーポイント（mainメソッド）
│   │   ├── Calculator.java       # 計算エンジン
│   │   └── operation/
│   │       ├── Operation.java    # 演算インターフェース
│   │       ├── AddOperation.java      # 足し算
│   │       ├── SubtractOperation.java # 引き算
│   │       ├── MultiplyOperation.java # 掛け算
│   │       └── DivideOperation.java   # 割り算
│   └── test/java/com/example/calculator/
│       ├── CalculatorTest.java              # Calculator の統合テスト
│       └── operation/
│           └── DivideOperationTest.java     # 割り算の単体テスト
├── pom.xml                # Maven 設定ファイル
├── Dockerfile             # マルチステージビルド用
├── docker-compose.yml     # 開発・実行環境の定義
├── .gitignore
├── .dockerignore
└── README.md
```

## アプリケーションの設計

### Calculator アプリ

四則演算を行うシンプルな電卓アプリケーション。以下の設計パターンを使用している。

**Operation インターフェース**

```java
public interface Operation {
    double apply(double a, double b);  // 計算を実行
    String getSymbol();                // 演算子記号を返す（"+", "-" 等）
}
```

各演算（Add, Subtract, Multiply, Divide）がこのインターフェースを実装する。

**Calculator クラス**

```java
// 演算子の文字列 → Operation 実装のマッピングを保持
Map<String, Operation> operations;

// 使い方
calculator.calculate(10, "+", 3);  // → 13.0
```

`Map` で演算子文字列と `Operation` 実装を紐づけ、`calculate()` メソッドで適切な演算を呼び出す。新しい演算を追加するときは `Operation` を実装して `register()` するだけで済む。

### テスト構成

| テストクラス | テスト内容 |
|------------|----------|
| `CalculatorTest` | 四則演算の結果確認、未対応演算子の例外テスト |
| `DivideOperationTest` | 通常の除算、ゼロ除算の例外テスト |
