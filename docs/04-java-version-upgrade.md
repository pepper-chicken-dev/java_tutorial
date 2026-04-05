# Java バージョンアップガイド（Java 8 → 21）

## 全体の流れ

```
1. 現状把握（依存関係の確認）
2. pom.xml のJavaバージョン変更
3. 依存ライブラリの更新
4. コンパイル・テストで問題の洗い出し
5. 非互換箇所の修正
6. 動作確認
```

## Step 1: 現状把握

### 依存関係の確認

```bash
# 依存関係のツリーを表示（どのライブラリが何に依存しているか）
mvn dependency:tree

# 出力例:
# com.example:myapp:jar:1.0
# ├── org.springframework:spring-core:jar:5.3.20
# │   └── org.springframework:spring-jcl:jar:5.3.20
# └── org.junit.jupiter:junit-jupiter:jar:5.9.0
```

```bash
# 依存関係の詳細情報を表示
mvn dependency:resolve

# 依存関係の競合を分析
mvn dependency:analyze
```

### 更新可能なライブラリの確認

**versions-maven-plugin** を使う（事前の pom.xml への追加不要）:

```bash
# 更新可能な依存ライブラリを一覧表示
mvn versions:display-dependency-updates

# 出力例:
# [INFO] org.springframework:spring-core ... 5.3.20 -> 6.1.5
# [INFO] org.junit.jupiter:junit-jupiter ... 5.9.0 -> 5.11.4

# 更新可能なプラグインを一覧表示
mvn versions:display-plugin-updates

# 更新可能な親POMを確認
mvn versions:display-parent-updates
```

## Step 2: pom.xml の Java バージョン変更

```xml
<properties>
    <!-- 変更前 -->
    <!-- <maven.compiler.source>1.8</maven.compiler.source> -->
    <!-- <maven.compiler.target>1.8</maven.compiler.target> -->

    <!-- 変更後 -->
    <maven.compiler.source>21</maven.compiler.source>
    <maven.compiler.target>21</maven.compiler.target>
</properties>
```

または `maven-compiler-plugin` で `release` を使う（推奨）:

```xml
<plugin>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <release>21</release>  <!-- source + target + bootclasspath を一括設定 -->
    </configuration>
</plugin>
```

> `release` は Java 9 以降で使える設定。`source`/`target` を個別に書くより安全。

## Step 3: 依存ライブラリの更新

### 手動で更新する場合

`mvn versions:display-dependency-updates` の結果を見て、`pom.xml` のバージョンを書き換える。

### 一括更新する場合

```bash
# 依存ライブラリを最新に一括更新（pom.xml が直接書き換わる）
mvn versions:use-latest-releases

# プラグインを最新に一括更新
mvn versions:use-latest-plugins

# 変更内容の確認（pom.xml.versionsBackup と比較）
diff pom.xml pom.xml.versionsBackup

# 問題があればロールバック
mvn versions:revert

# 問題なければバックアップを削除して確定
mvn versions:commit
```

> 一括更新はメジャーバージョンが上がることもあるため、必ず差分を確認すること。

## Step 4: コンパイル・テストで問題の洗い出し

```bash
# まずコンパイルが通るか確認
mvn clean compile

# テストも含めて確認
mvn clean test

# 全フェーズを通して確認
mvn clean verify
```

### よくあるエラーと対処

#### javax → jakarta の移行（Java 8 → 21 で最大の変更点）

Java 11 以降、Java EE が Jakarta EE に移行した。パッケージ名が変わっている:

```java
// 変更前（Java 8 時代）
import javax.servlet.http.HttpServlet;
import javax.persistence.Entity;

// 変更後（Java 21）
import jakarta.servlet.http.HttpServlet;
import jakarta.persistence.Entity;
```

対応する依存ライブラリも変わる:

```xml
<!-- 変更前 -->
<dependency>
    <groupId>javax.servlet</groupId>
    <artifactId>javax.servlet-api</artifactId>
</dependency>

<!-- 変更後 -->
<dependency>
    <groupId>jakarta.servlet</groupId>
    <artifactId>jakarta.servlet-api</artifactId>
</dependency>
```

#### 削除された API

Java 9 以降で削除されたモジュールの例:

| 削除されたモジュール | 代替の依存ライブラリ |
|-------------------|-------------------|
| `java.xml.bind`（JAXB） | `jakarta.xml.bind:jakarta.xml.bind-api` + `org.glassfish.jaxb:jaxb-runtime` |
| `java.activation` | `jakarta.activation:jakarta.activation-api` |
| `java.corba` | 代替なし（廃止） |
| `java.xml.ws`（JAX-WS） | `jakarta.xml.ws:jakarta.xml.ws-api` |

#### リフレクション関連の警告・エラー

Java 16 以降、内部 API へのリフレクションがデフォルトで禁止:

```
java.lang.reflect.InaccessibleObjectException:
  Unable to make field private final byte[] java.lang.String.value accessible
```

一時的な回避策（JVM オプション）:

```bash
java --add-opens java.base/java.lang=ALL-UNNAMED -jar app.jar
```

> ただし根本的にはライブラリの更新で解決すべき。

## Step 5: 便利なツールまとめ

### Maven コマンド

| コマンド | 用途 |
|---------|------|
| `mvn dependency:tree` | 依存関係のツリー表示 |
| `mvn dependency:analyze` | 未使用・未宣言の依存関係を検出 |
| `mvn versions:display-dependency-updates` | 更新可能なライブラリを表示 |
| `mvn versions:display-plugin-updates` | 更新可能なプラグインを表示 |
| `mvn versions:use-latest-releases` | 依存ライブラリを一括更新 |
| `mvn enforcer:enforce` | バージョンルールの強制（CI 向け） |

### 外部ツール

| ツール | 用途 |
|-------|------|
| **OpenRewrite** | コードの自動変換（javax → jakarta の一括置換など） |
| **jdeps**（JDK 付属） | 内部 API の使用箇所を検出 |
| **Dependabot / Renovate** | GitHub 上で依存ライブラリの更新 PR を自動作成 |
| **SDKMAN** | 複数の Java バージョンを簡単に切り替え |

### jdeps の使い方

```bash
# JAR が使用している内部 API を検出
jdeps --jdk-internals target/myapp.jar

# 出力例:
# myapp.jar -> java.base
#   com.example.MyClass -> sun.misc.Unsafe (JDK internal API)
```

### OpenRewrite の使い方

`pom.xml` に追加して実行するだけで、コードを自動変換してくれる:

```bash
# Java 21 向けの自動マイグレーション
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run \
  -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-migrate-java:RELEASE \
  -Drewrite.activeRecipes=org.openrewrite.java.migrate.UpgradeToJava21
```

## Step 6: 推奨する進め方

1. **段階的に上げる**のが安全（8 → 11 → 17 → 21）
   - 各バージョンで何が消えたか把握しやすい
   - 問題の切り分けがしやすい
2. **テストを先に充実させる** → バージョンを上げる → テストで壊れた箇所を修正
3. **CI で複数バージョンのビルドを回す**と移行中も安心
