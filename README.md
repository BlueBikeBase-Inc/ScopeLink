# ScopeLink

Embeddable, protocol-agnostic network camera integration toolkit.

ScopeLinkは、ネットワークカメラの機種や通信プロトコルの違いを
抽象化し、任意のシステムへ組み込むための汎用ソフトウェアコンポーネントです。

## Overview — 概要

ScopeLinkは、二つの機能を提供することを目的としています。

- **ScopeLink Core** — 機器の機能の抽象化・統合
- **Embedding API / SDK** — 外部システムへの組み込み

映像取得、音声取得、PTZ操作、双方向通話、機器情報取得などを、
対象機器の対応能力に応じて利用可能にすることを目指します。

ScopeLink自体は、監視カメラ管理システムや映像配信サービスではありません。

## Design Principles — 設計思想

- Library-first
- Bring Your Own Device (BYOD)
- Headless and UI-independent
- Protocol abstraction
- Modular architecture
- On-demand resource management
- Dependency inversion
- Separation of business logic and device functionality

市販機器、自社製機器、自作機器を区別せず、
対応する通信仕様および機器特性に基づいて扱います。

制御機能とメディア機能は独立して利用できます。

専用サーバーやデータベースの導入を必須としません。
ただし、利用環境に応じて通信ゲートウェイや
メディア中継エンジンが必要になる場合があります。

## Architecture — アーキテクチャ

```mermaid
flowchart TD
    App[External Applications]
    SDK[Embedding API / SDK]
    Core[ScopeLink Core]
    Control[Control]
    Media[Media]
    Device[Device]
    Profile[Profile]
    Resources[Vendor Resources]
    ONVIF[ONVIF Implementation]
    RTSP[RTSP Implementation]
    MediaMTX[MediaMTX Integration]
    Camera[Network Camera]

    App --> SDK
    SDK --> Core
    Core --> Control
    Core --> Media

    Control --> Device
    Media --> Device

    Device --> Profile
    Profile --> Resources

    Control --> ONVIF
    Media --> RTSP
    Media --> MediaMTX

    ONVIF --> Camera
    RTSP --> Camera
    MediaMTX --> Camera
```

この図は論理的な機能構成を示しており、
実行時の配置やGradleの依存方向を固定するものではありません。

## Modules — モジュール構成

ScopeLinkは、同一リポジトリ内で独立した機能モジュールを
開発するモジュラーライブラリとして設計します。

| Module | Responsibility |
| --- | --- |
| resources | ベンダ・機種別の宣言的定義 |
| profile | 機種定義の取得・階層解決 |
| device | 利用対象となる個体の指定 |
| control | 機器制御の共通インターフェース |
| control-onvif | ONVIF / SOAP通信の実装 |
| media | 映像・音声の共通インターフェース |
| media-rtsp | RTSP接続情報およびセッション処理 |
| media-mediamtx | MediaMTXによる取得・中継・分配 |
| core | 機能統合・ライフサイクル管理 |
| api | 外部向けAPI契約 |
| sdk | 外部システムへの組み込み |
| adaptors/foundation | Application Foundationとの統合 |
| adaptors/web | Web環境への適応 |
| examples | 利用例・実機検証 |

上記には将来実装予定のモジュールが含まれます。

### Profile and Device

Profileは、機種固有の利用方法や互換性を表現します。

Deviceは、利用側システムが指定する個体を表現します。

- Profile: How to use the model.
- Device: Which device to use.

機種定義と個体固有の設定を分離し、
実機情報の取得をすべての機能の必須条件とはしません。

### Control and Media

制御機能とメディア機能は、共通のProfileおよびDeviceを
利用しつつ、独立して提供されます。

ONVIFなどによる機器制御のみを利用する構成と、
RTSPなどによるメディア取得のみを利用する構成の
両方を対象とします。

メディア処理については、MediaMTXなどの既存エンジンを
交換可能な実装として活用する方針です。

## Technology — 使用技術

| Technology | Responsibility |
| --- | --- |
| Kotlin Multiplatform | ドメインモデル・抽象化・機能統合・API |
| Kotlin/JVM | JVM固有のリソース取得・処理 |
| TOML | ベンダ・機種別定義 |
| MediaMTX / Go | メディア処理エンジン候補 |
| Kotlin/Wasm | Web向け共通ロジックの実装候補 |
| TypeScript | Web向け組み込みインターフェース候補 |
| Rust | 必要に応じたネイティブ処理の実装候補 |

使用技術は、それぞれの責務および実装上の必要性に応じて選定します。

## Scope of Responsibility — 責務境界

### ScopeLink

- 機種固有の通信仕様・互換性の解決
- 実機との通信
- 対応機能の抽象化
- 機器制御
- 映像・音声の取得および分配
- 技術的なリソース・ライフサイクル管理
- 外部システムへの組み込みインターフェース

### External Applications

- 機器の登録・削除・永続化
- 個体固有の接続設定
- 認証情報の保管・管理
- ユーザー・会員管理
- 利用権限および排他制御ポリシー
- 料金・利用時間等のビジネスロジック
- UI・UX

利用者固有の認証情報を、
ScopeLinkの機種定義に含めることはありません。

## Prerequisites — 利用前提条件

ScopeLink adopts a Bring Your Own Device (BYOD) approach.

ScopeLinkを利用する前に、対象機器について以下の初期設定を
完了している必要があります。

- ネットワークへの接続
- 機器の初期有効化
- RTSP、ONVIFなどの通信プロトコルの有効化
- 接続に必要なカメラアカウントの作成
- 実行環境から機器へのネットワーク到達性の確保

これらの設定方法は、メーカー、機種、ファームウェアによって
異なります。必要に応じてメーカー公式アプリケーション、
Web設定画面、または専用設定ツールを利用してください。

ScopeLinkは、メーカー独自の初期設定および
アカウント管理機能を代替するものではありません。

## Device Setup Guides — メーカー別導入ガイド

- [TP-Link / Tapo](docs/vendors/tp-link.md)
- [Hikvision](docs/vendors/hikvision.md)
- [EZVIZ](docs/vendors/ezviz.md)
- [JOOAN](docs/vendors/jooan.md)

すべての機器がScopeLinkのすべての機能に対応することを
保証するものではありません。

利用可能な機能は、対象機器の能力および
通信プロトコルの対応状況によって決定されます。

## Development Status — 開発状況

ScopeLink is currently under active development.

- [x] Initial architecture
- [x] Vendor and model definitions
- [x] Hierarchical profile resolution
- [x] Initial device model
- [ ] Credential resolution
- [ ] Control abstraction
- [ ] ONVIF implementation
- [ ] Media abstraction
- [ ] RTSP implementation
- [ ] MediaMTX integration
- [ ] Audio and two-way communication
- [ ] Core integration
- [ ] Embedding API / SDK
- [ ] Platform adaptors

### Build and Test

```bash
./gradlew :profile:jvmTest --info
./gradlew :device:jvmTest --info
```

## Documentation — ドキュメント

- [Architecture](docs/architecture.md)
- [Device Registration](docs/device-registration.md)
- [Vendor Setup Guides](docs/vendors/)
