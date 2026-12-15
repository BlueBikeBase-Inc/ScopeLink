# Device Registration

## Registration Flow

1. メーカー固有の初期設定を完了する。
2. 接続情報および認証情報への参照を登録する。
3. Device Probeによって通信可能性を確認する。
4. 機器情報および対応能力を取得する。
5. メーカー・機種固有のProfileを解決する。
6. 利用可能な機能を構成する。

## Configuration Resolution

優先度の高い順に設定を解決する。

1. Explicit Override
2. Verified Device Metadata
3. Model Profile
4. Vendor Profile
5. Generic Defaults

接続設定の上書きによって、
存在しない機器能力を有効化してはならない。

## Credential Management

認証情報はバンドルリソースに含めない。

外部のCredential Providerを通じて取得し、
通常設定、公開APIおよびログと分離する。

## Capability Status

各機能の対応状態は独立して管理する。

- Supported
- Unsupported
- Unknown

接続失敗のみを根拠として、
機器の能力が存在しないとは判定しない。
