# Docker と Colima の使い方

## Docker とは

Docker はアプリケーションを「コンテナ」と呼ばれる隔離された環境で実行するツール。
コンテナには OS、ランタイム、ライブラリが全て含まれるため、「自分の環境では動くのに…」という問題が起きない。

### 主要な概念

| 概念 | 説明 |
|------|------|
| **イメージ** | コンテナの設計図。Dockerfile から作成する |
| **コンテナ** | イメージから起動した実行環境のインスタンス |
| **ボリューム** | コンテナが削除されてもデータを保持する仕組み |
| **Dockerfile** | イメージの作成手順を記述したファイル |
| **Docker Compose** | 複数コンテナの構成を YAML で定義・管理するツール |

### イメージとコンテナの関係

```
Dockerfile → (docker build) → イメージ → (docker run) → コンテナ
                                  ↑                         ↑
                          設計図・テンプレート           実行中のインスタンス
                          変更不可（immutable）         起動・停止・削除できる
```

## Colima とは

macOS では Linux コンテナをネイティブに実行できないため、Linux の仮想マシン（VM）が必要になる。
Colima は macOS 向けの軽量な Docker ランタイムで、Docker Desktop の代替として CLI のみで動作する。

```
Mac ホスト → Colima (VM管理) → Linux VM → Docker Engine
                                            ↑
                                    docker コマンドがここに接続
```

### Colima コマンド

```bash
# VM の起動（初回はイメージダウンロードがあるため時間がかかる）
colima start

# VM の停止
colima stop

# VM の状態確認
colima status

# VM の削除（データも消える）
colima delete

# リソースを指定して起動（CPU 4コア、メモリ 8GB、ディスク 50GB）
colima start --cpu 4 --memory 8 --disk 50
```

## Docker コマンド

### 基本コマンド

```bash
# Docker の動作確認
docker info

# イメージの一覧
docker images

# コンテナの一覧（実行中のみ）
docker ps

# コンテナの一覧（停止中も含む）
docker ps -a

# 不要なイメージ・コンテナを一括削除
docker system prune
```

### コンテナの操作

```bash
# イメージからコンテナを起動（--rm: 終了時にコンテナを自動削除）
docker run --rm -it maven:3.9-eclipse-temurin-21 bash

# ホストのディレクトリをコンテナにマウントして起動
docker run --rm -it -v $(pwd):/app -w /app maven:3.9-eclipse-temurin-21 bash

# 実行中のコンテナに入る
docker exec -it <コンテナ名> bash

# コンテナの停止
docker stop <コンテナ名>
```

### イメージのビルド

```bash
# Dockerfile からイメージをビルド
docker build -t my-app .

# ビルドしたイメージを実行
docker run --rm my-app
```

## Docker Compose

複数のコンテナをまとめて管理するツール。`docker-compose.yml` に構成を定義する。

### このプロジェクトの docker-compose.yml

```yaml
services:
  dev:                                        # 開発用コンテナ
    image: maven:3.9-eclipse-temurin-21       # Maven + JDK 21 のイメージ
    volumes:
      - .:/app                                # ホストのソースをマウント
      - maven-cache:/root/.m2                 # Maven キャッシュを永続化
    working_dir: /app
    stdin_open: true                          # 標準入力を開いたままにする
    tty: true                                 # 疑似端末を割り当てる
    command: /bin/bash

  app:                                        # 本番ビルド用コンテナ
    build:
      context: .
      dockerfile: Dockerfile

volumes:
  maven-cache:                                # 名前付きボリューム
```

### Docker Compose コマンド

```bash
# 開発コンテナに入る（--rm: 終了時にコンテナを削除）
docker compose run --rm dev bash

# app サービスをビルドして起動
docker compose up app --build

# バックグラウンドで起動
docker compose up -d app --build

# サービスの停止
docker compose down

# ボリュームも含めて全て削除
docker compose down -v
```

## Dockerfile（マルチステージビルド）

このプロジェクトの Dockerfile はマルチステージビルドを使用している。

```dockerfile
# === Stage 1: ビルド ===
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:resolve          # 依存関係を先にダウンロード（キャッシュ活用）
COPY src ./src
RUN mvn clean package -DskipTests   # JAR をビルド

# === Stage 2: 実行 ===
FROM eclipse-temurin:21-jre-alpine  # JRE のみの軽量イメージ
WORKDIR /app
COPY --from=build /app/target/calculator-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### マルチステージビルドのメリット

| | ビルドステージ | 実行ステージ |
|---|---|---|
| ベースイメージ | maven (JDK + Maven 入り、約800MB) | jre-alpine (JREのみ、約180MB) |
| 含まれるもの | ソースコード、ビルドツール、依存関係 | JAR ファイルのみ |
| 用途 | コンパイル・テスト・パッケージング | アプリケーションの実行 |

最終イメージにはビルドツールやソースコードが含まれないため、イメージサイズが小さく安全。

### Docker レイヤーキャッシュ

```dockerfile
COPY pom.xml .                  # pom.xml が変わらなければ…
RUN mvn dependency:resolve      # この層はキャッシュが使われる
COPY src ./src                  # ソースコードの変更はここから
RUN mvn clean package           # ソース変更時のみ再ビルド
```

`pom.xml` を先にコピーして依存関係を解決することで、ソースコードだけ変更した場合は依存関係のダウンロードをスキップできる。
