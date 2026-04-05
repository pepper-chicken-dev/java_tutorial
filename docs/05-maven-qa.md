# Maven / JAR / ビルドに関する Q&A

## Q1. `mvn compile` は何を行っている？

`validate → compile` の順にフェーズが実行される。

- `src/main/java/` 配下の `.java` ファイルを `javac` でコンパイル
- コンパイル結果（`.class` ファイル）を `target/classes/` に出力
- `pom.xml` の `compile` スコープの依存ライブラリをクラスパスに含める
- 依存ライブラリが未ダウンロードなら Maven Central から `~/.m2/repository/` にダウンロードされる

テストコード（`src/test/java/`）はコンパイルされない。テストは `test` フェーズ以降。

---

## Q2. Eclipse のエクスポートで「JAR」と「実行可能 JAR」は何が違う？

| 種類 | Main-Class | `java -jar` で実行 | 用途 |
|------|-----------|-------------------|------|
| JAR | なし | 不可 | ライブラリとして他プロジェクトから参照 |
| 実行可能 JAR | あり | 可能 | アプリケーションとして配布・実行 |

技術的な差は `META-INF/MANIFEST.MF` 内の `Main-Class` の1行があるかないか。

実行可能 JAR エクスポート時には依存ライブラリの扱い方も選択できる:

- **Extract required libraries into JAR** - 依存を展開して1つの JAR に統合（fat JAR）
- **Package required libraries into JAR** - 依存の JAR をそのまま中に入れる
- **Copy required libraries into sub-folder** - 依存を隣のフォルダに配置

---

## Q3. `maven-jar-plugin` で指定しているクラスはエントリポイントがあるクラスのこと？

はい。`public static void main(String[] args)` メソッドを持つクラスを指定する。

```
java -jar target/calculator-1.0-SNAPSHOT.jar
  → MANIFEST.MF の Main-Class を見る
    → com.example.calculator.App を探す
      → App.main(String[] args) を実行
```

`main` メソッドがないクラスを指定すると `Main method not found` エラーになる。

---

## Q4. Main-Class の指定方法は `maven-jar-plugin` か `MANIFEST.MF` か？

両方。ただし役割が異なる。

```
maven-jar-plugin の設定（pom.xml）
  ↓ mvn package 時に自動生成
MANIFEST.MF（target/META-INF/MANIFEST.MF）
  ↓ java -jar 実行時に参照
main メソッドの実行
```

- **Maven を使っている場合** → `pom.xml` で指定すれば `MANIFEST.MF` は自動生成される
- **Maven を使わない場合** → `MANIFEST.MF` を自分で書いて JAR に含める

---

## Q5. plugin がない場合、Manifest を用意すれば `mvn clean package` で実行可能 JAR が作れる？

そのままでは不十分。

`maven-jar-plugin` は Maven にデフォルトで組み込まれているが、デフォルトでは `Main-Class` を設定しない。さらに Maven はデフォルトで独自の `MANIFEST.MF` を生成して上書きするため、自分で置いたファイルが無視される。

反映させるには結局 `pom.xml` での設定が必要:

```xml
<plugin>
    <artifactId>maven-jar-plugin</artifactId>
    <configuration>
        <archive>
            <manifestFile>src/main/resources/META-INF/MANIFEST.MF</manifestFile>
        </archive>
    </configuration>
</plugin>
```

素直に `pom.xml` の `mainClass` で指定するのが一番シンプル。

---

## Q6. `mvn clean package` の `clean` は何？

`target/` ディレクトリを丸ごと削除するフェーズ。

| コマンド | 動作 |
|---------|------|
| `mvn package` | 前回の `target/` が残ったまま上書きビルド |
| `mvn clean package` | `target/` を削除 → まっさらな状態からビルド |

ソースから削除したクラスの `.class` ファイルが `target/` に残る問題を防げる。

---

## Q7. `mvn clean install` もある？

ある。`mvn clean package` との違いは `install` フェーズが追加される点。

```
clean → validate → compile → test → package → verify → install
```

`install` はビルドした JAR を `~/.m2/repository/` にコピーする。

| コマンド | 用途 |
|---------|------|
| `mvn clean package` | JAR を作って自分で実行するだけ |
| `mvn clean install` | 他のプロジェクトから依存関係として参照したいとき |

---

## Q8. `install` は pom で指定したパッケージを `.m2` に配置する認識で合っている？

合っている。`pom.xml` の識別情報がそのままディレクトリ構造とファイル名になる。

```
<groupId>com.example</groupId>       → com/example/
<artifactId>calculator</artifactId>  → calculator/
<version>1.0-SNAPSHOT</version>      → 1.0-SNAPSHOT/

→ ~/.m2/repository/com/example/calculator/1.0-SNAPSHOT/calculator-1.0-SNAPSHOT.jar
```

他のプロジェクトからは `<dependency>` に同じ `groupId`/`artifactId`/`version` を書くだけで参照できる。

---

## Q9. Docker を使用している場合、Eclipse や IntelliJ でデバッグできる？

できる。**リモートデバッグ**を使う。

### 手順

1. JVM をデバッグモードで起動する

```bash
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:5005 -jar app.jar
```

2. Docker でポートを公開する

```yaml
ports:
  - "5005:5005"
```

3. IDE から接続する
   - Eclipse: 「Debug Configurations」→「Remote Java Application」→ `localhost:5005`
   - IntelliJ: 「Run/Debug Configurations」→「Remote JVM Debug」→ `localhost:5005`

ただし設定の手間があるため、デバッグ時だけローカルで動かすという使い分けも一般的。

---

## Q10. Eclipse のデバッグ時に型（クラス）を指定する UI は何だった？

「Debug Configurations」の「Main class」を指定する画面。どの `main` メソッドからプログラムを起動するかを聞いている。

1つのプロジェクトに `main` メソッドを持つクラスが複数あり得るため、ユーザーに選ばせている。

| ツール | エントリポイントの指定方法 |
|-------|------------------------|
| Eclipse（実行/デバッグ） | Debug Configurations の「Main class」 |
| Eclipse（エクスポート） | 実行可能 JAR エクスポート時の「Launch configuration」 |
| Maven | `maven-jar-plugin` の `<mainClass>` |
| 最終的な成果物 | `MANIFEST.MF` の `Main-Class` |

全部「`main` メソッドがあるクラスはどれ？」という同じ質問を、場面ごとに異なる UI やファイルで聞いているだけ。

---

## Q11. Eclipse から IntelliJ に移行した際にコンパイルできなくなる原因は？

### 主な原因

| 原因 | 詳細 |
|------|------|
| **JDK の設定が違う** | Eclipse と IntelliJ で異なる JDK を参照している。IntelliJ は「File → Project Structure → Project SDK」で確認 |
| **ソースレベルの不一致** | Eclipse は `.settings/org.eclipse.jdt.core.prefs`、IntelliJ は `.idea/` 配下にそれぞれ Java バージョンを持つ。両者が別のバージョンを指していることがある |
| **Eclipse 固有の設定に依存** | `.classpath` や `.project` で設定していた依存関係やソースフォルダの認識が IntelliJ に引き継がれない |
| **アノテーションプロセッサの設定** | Lombok などを使っている場合、IntelliJ では明示的に有効化が必要（Settings → Build → Compiler → Annotation Processors → Enable） |
| **エンコーディングの違い** | Eclipse が MS932（Windows デフォルト）、IntelliJ が UTF-8 など |

### Maven でビルドできるなら本質的には問題ない

```
mvn clean package  → 成功する
IntelliJ の GUI   → エラーが出る
```

この状態ならコード自体は正しく、IntelliJ の設定だけの問題。

### 根本的な解決策: IntelliJ に Maven の設定を使わせる

IntelliJ で `pom.xml` を開いて「Import as Maven Project」すると、JDK バージョン・依存関係・ソースフォルダを全部 `pom.xml` から読み取ってくれるので、大半の問題が解消する。

```
pom.xml が正（Single Source of Truth）
  ├── mvn コマンド → pom.xml を読む → ビルド成功
  ├── IntelliJ    → pom.xml を読む → ビルド成功
  └── Eclipse     → pom.xml を読む → ビルド成功
```

`pom.xml` に全てを定義しておけば IDE に依存しなくなる。これが Maven の本来の価値であり、Eclipse 固有の `.classpath` や IntelliJ 固有の `.idea/` に頼らず `pom.xml` を正とすることで IDE の移行問題は起きにくくなる。
