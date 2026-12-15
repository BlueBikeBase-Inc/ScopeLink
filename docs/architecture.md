# ScopeLink Architecture

## Purpose

ネットワークカメラの視聴・操作・通話機能を抽象化し、
任意のアプリケーションから利用可能にする。

## Design Principles

- Library First
- Headless First
- BYOD First
- On-Demand First

コンポーネントを通信上の立場や配置場所ではなく、
責務と提供能力によって定義する。

## Components

| Component | Responsibility |
| --- | --- |
| Core | 共通機器モデル・機能統括 |
| Profile | メーカー・機種固有設定 |
| Provider | 外部設定および認証情報の供給 |
| Device Probe | 接続・能力検証 |
| Device Engine | 機器通信・操作 |
| Media Engine | 映像・音声取得と分配 |
| API / SDK | 外部への機能提供 |
| Integration | 各種実行環境への統合 |

## Responsibility Boundary

メーカー独自の初期設定、ビジネスロジック、
会員管理および操作権の配分ポリシーは責任範囲外とする。

## Implementation Status

設計段階。言語間の通信方式および
具体的な依存関係は実装検証後に確定する。
