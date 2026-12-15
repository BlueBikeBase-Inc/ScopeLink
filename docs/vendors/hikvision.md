# Hikvision

## Provisioning

機種別の公式手順に従って以下を設定する。

- 機器の初期有効化
- ネットワーク接続
- ONVIFの有効化
- ONVIFアカウントの作成

## Connection Candidates

| Parameter | Candidate |
| --- | --- |
| RTSP port | 554 |
| Main stream | /Streaming/Channels/101 |
| Sub stream | /Streaming/Channels/102 |

これらは機種によって異なるため、
実機による検証が必要。

## Official Reference

https://supportusa.hikvision.com/support/solutions/articles/17000128730-how-do-i-enable-onvif-on-a-hikvision-camera-
