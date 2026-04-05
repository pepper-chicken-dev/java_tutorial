# Maven の使い方

## Maven とは

Maven は Java プロジェクトの**ビルドツール**兼**依存関係管理ツール**。
プロジェクトの構成、依存ライブラリ、ビルド手順を `pom.xml` に定義する。

### Maven が解決する問題

- ライブラリの手動ダウンロード・管理が不要
- ビルド手順が標準化される（どのプロジェクトでも同じコマンドで動く）
- テスト実行が統合されている

## pom.xml の構成

`pom.xml`（Project Object Model）は Maven プロジェクトの中心的な設定ファイル。

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project>
    <modelVersion>4.0.0</modelVersion>

    <!-- === プロジェクトの識別情報 === -->
    <groupId>com.example</groupId>        <!-- 組織・グループの識別子 -->
    <artifactId>calculator</artifactId>   <!-- プロジェクト名 -->
    <version>1.0-SNAPSHOT</version>       <!-- バージョン -->
    <packaging>jar</packaging>            <!-- 出力形式 -->

    <!-- === プロジェクト全体の設定 === -->
    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <!-- === 依存ライブラリ === -->
    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.11.4</version>
            <scope>test</scope>           <!-- テスト時のみ使用 -->
        </dependency>
    </dependencies>

    <!-- === ビルド設定 === -->
    <build>
        <plugins>
            <!-- コンパイラ設定 -->
            <plugin>
                <artifactId>maven-compiler-plugin</artifactId>
                <configuration>
                    <release>21</release>
                </configuration>
            </plugin>
            <!-- JAR にメインクラスを設定 -->
            <plugin>
                <artifactId>maven-jar-plugin</artifactId>
                <configuration>
                    <archive>
                        <manifest>
                            <mainClass>com.example.calculator.App</mainClass>
                        </manifest>
                    </archive>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 依存関係のスコープ

| スコープ | 説明 | 例 |
|---------|------|-----|
| `compile` | デフォルト。コンパイル・実行時に使用 | ライブラリ全般 |
| `test` | テスト時のみ使用。本番 JAR には含まれない | JUnit, Mockito |
| `provided` | コンパイル時は使うが、実行時は環境が提供 | Servlet API |
| `runtime` | コンパイル時は不要だが、実行時に必要 | JDBC ドライバ |

## ディレクトリ構成（Maven 標準レイアウト）

Maven はディレクトリ構成が決まっている。この規約に従うことで設定が最小限で済む。

```
project-root/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/          # プロダクションコード
│   │   └── resources/     # 設定ファイル等（application.properties など）
│   └── test/
│       ├── java/          # テストコード
│       └── resources/     # テスト用リソース
└── target/                # ビルド出力（自動生成、Git管理外）
    ├── classes/           # コンパイル済みクラスファイル
    ├── test-classes/      # コンパイル済みテストクラス
    └── *.jar              # パッケージされた JAR ファイル
```

## ビルドライフサイクル

Maven のビルドは「フェーズ」の連鎖で構成される。あるフェーズを実行すると、それより前のフェーズも全て実行される。

```
validate → compile → test → package → verify → install → deploy
```

### よく使うコマンド

```bash
# コンパイルのみ
mvn compile

# テストを実行（compile も自動実行される）
mvn test

# JAR ファイルを生成（compile → test → package の順に実行）
mvn package

# target/ ディレクトリを削除してからビルド
mvn clean package

# テストをスキップしてビルド
mvn package -DskipTests

# 依存関係をダウンロード
mvn dependency:resolve

# 依存関係のツリーを表示
mvn dependency:tree

# ローカルリポジトリにインストール
mvn install
```

### フェーズの詳細

| フェーズ | 説明 | 実行されるタイミング |
|---------|------|-------------------|
| `validate` | プロジェクトの設定が正しいか検証 | 全てのビルドの最初 |
| `compile` | `src/main/java` をコンパイル | `mvn compile` 以降 |
| `test` | `src/test/java` を実行 | `mvn test` 以降 |
| `package` | JAR/WAR ファイルを作成 | `mvn package` 以降 |
| `verify` | 統合テスト結果の検証 | `mvn verify` 以降 |
| `install` | ローカルリポジトリ（~/.m2）にインストール | `mvn install` 以降 |
| `deploy` | リモートリポジトリにデプロイ | `mvn deploy` |

## Maven リポジトリ

Maven は依存ライブラリを「リポジトリ」から取得する。

```
Maven Central（リモート）
    ↓ ダウンロード
~/.m2/repository/（ローカルキャッシュ）
    ↓ 参照
プロジェクトのビルド
```

| リポジトリ | 場所 | 説明 |
|-----------|------|------|
| **Central** | repo.maven.apache.org | 公式のリモートリポジトリ。大半のライブラリがここにある |
| **Local** | `~/.m2/repository/` | ダウンロード済みライブラリのキャッシュ |

このプロジェクトでは Docker の名前付きボリューム `maven-cache` で `/root/.m2` を永続化しているため、コンテナを再起動しても依存関係の再ダウンロードが不要。

## プラグイン

Maven の機能はプラグインで拡張する。このプロジェクトで使用しているプラグイン:

| プラグイン | 用途 |
|-----------|------|
| `maven-compiler-plugin` | Java のコンパイル設定（バージョン指定など） |
| `maven-jar-plugin` | JAR ファイルの作成設定（メインクラス指定など） |
| `maven-surefire-plugin` | テストの実行（JUnit 5 対応に必要） |

## JAR ファイルの実行

```bash
# ビルド
mvn clean package

# 実行
java -jar target/calculator-1.0-SNAPSHOT.jar
```

`maven-jar-plugin` で `mainClass` を設定しているため、`java -jar` で直接実行できる。

## トラブルシューティング

### よくある問題と対処法

**依存関係のダウンロードが失敗する**
```bash
# ローカルキャッシュを削除して再試行
mvn dependency:purge-local-repository
mvn clean install
```

**テストが見つからない**
- テストクラスが `src/test/java/` に配置されているか確認
- クラス名が `*Test.java` で終わっているか確認（Surefire の規約）
- `maven-surefire-plugin` がプラグインに含まれているか確認

**Java バージョンのエラー**
```bash
# コンテナ内の Java バージョンを確認
java -version

# pom.xml の設定を確認
# <maven.compiler.source> と <maven.compiler.target> が一致しているか
```
