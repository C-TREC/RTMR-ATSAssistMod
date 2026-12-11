# RTMR-ATSAssistMod

[繁體中文](#繁體中文) ｜ [日本語](#日本語) ｜ [English](#english)

## 繁體中文

本專案以 Kai-Z-JP 的 [ATSAssistMod](https://github.com/Kai-Z-JP/ATSAssistMod) 為基礎，依原作採用的 GPL-3.0 授權修改原始碼，把 ATSAssistMod 1.8.0-rc.2 移植到 Minecraft 1.20.1，作為 [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn)（RTMR）的附加模組使用。移植版的問題請回報到本專案的 [Issues](https://github.com/C-TREC/RTMR-ATSAssistMod/issues)。

ATSAssistMod 可以在 RTM 的路線上設置地上子，構成 ATC、TASC、ATO 與列車保護裝置，也提供 IFTTT 方塊、車載保護裝置切換器，以及給追加包腳本使用的 API（`jp.kaiz.atsassistmod.api`）。遊戲中的行為與原作 1.7.10 版相同，NBT、封包與翻譯鍵也沿用原作。

### 需求

Minecraft 1.20.1，並安裝 RealTrainMod:Reborn 0.3.6-beta 以上與 Architectury API 9.2.14 以上。Fabric 版需要 Fabric Loader 0.15.11 以上與 Fabric API 0.92.3+1.20.1；Forge 版需要 Forge 47。伺服器與用戶端都要安裝。

### 下載與安裝

請從 [Releases](https://github.com/C-TREC/RTMR-ATSAssistMod/releases) 下載與載入器相符的 jar（`ATSAssistMod-fabric-1201-*.jar` 或 `ATSAssistMod-forge-1201-*.jar`），放入 `mods` 資料夾。

用 RealTrainMod:Reborn 開啟 1.7.10 或 1.12.2 的舊世界時，RTMR 的轉換器會先把 ATSAssistMod 的方塊暫存為佔位方塊，安裝本模組後會在區塊載入時自動還原，設定也一併保留。箱子、物品展示框、掉落物、終界箱與玩家物品欄裡的佔位物品同樣會還原。轉換前請務必備份世界。

### 與原作的差異

除了配合 Minecraft 1.20.1 與 RTMR 所必需的修改，以及下面說明的列車控制方式，遊戲行為沒有變更。主要差異如下：登錄名稱改為小寫（`atsassistmod:groundunit` 等）；封包改在伺服器主執行緒處理；比較器讀不到方塊實體時回傳 0，而不是讓遊戲崩潰；IFTTT 的 SetBlock 遇到沒有對應方塊的舊數字 ID 時不放置方塊。原作中任何玩家都能透過封包設置地上子、IFTTT 的 JavaScript 在伺服器執行等行為維持不變，請只在信任的伺服器上使用。

ATC、TASC、ATO 與列車保安裝置不再直接扳動司機的把手，而是透過 RealTrainMod:Reborn 的列車自動控制通道下達指令，由 RTMR 與把手合併：保安裝置與緊急煞車按鈕走保護通道，ATO 與 TASC 走自動運轉通道。原作固定使用 RTM 預設段位表的段位（B4、B7、P5 等），現在改依各車自己的段位表換算，段數不同的列車也能正確制動。速度預告與 TASC 在所需減速度超過與原作相同的門檻後開始制動，之後依所需減速度直接下指令，不再在 B4 到 EB 之間切換。TASC 停車後會保持制動，直到司機扳動把手；緊急煞車按鈕會保持到列車停止且司機把把手扳到緊急煞車段為止。實體主控器視為司機的把手。

ATO 以 ATO 速限減 1 km/h 為目標，使用 RTMR 的細分出力段位定速：持續量測行車阻力（平地的滾動阻力、坡道的坡度），選擇最接近所需的出力段，在平地與上坡保持出力行駛，不再像原作那樣在全力加速與惰行之間反覆切換。由於 RTM 的制動不計入坡度，下坡時改為惰行與輕度制動交替，並盡量減少緩解的次數。速度預告、TASC 與 ATO 在制動途中所需減速度變小時，會降到最低一段制動而不緩解成惰行，直到滿足預告速度或列車停止為止。這些制動在同一個段位內以細分段調整，只有需要的減速度明顯超出目前段位時才換段，減弱一段前也會先保持一小段時間，避免在兩個段位之間來回跳動而反覆發出緩解音。TASC 停車時與停車後保持的制動為 B5（原作為 B7）；減速途中會讓所需減速度逐漸接近 B5，最後一公尺改用 B5 時即可停在停止位置。TASC 的距離改從列車實際碰到地上子的位置起算，不再因偵測時機而少算一個 tick 的行進距離。

### 建置

需要 JDK 17。先取得 [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn) 的 `v0.3.6-beta` 標籤並以 `./gradlew build` 建置，放在本專案旁邊的 `RealTrainMod-Reborn` 資料夾；放在其他位置時，請在 `local.properties` 寫入 `rtm_dir=<路徑>`。接著執行 `./gradlew build`，jar 會輸出到 `fabric/build/libs` 與 `forge/build/libs`。

### 授權

GPL-3.0，詳見 [LICENSE](LICENSE)。原作 ATSAssistMod 的著作權屬於 Kaiz_JP。本專案自 2026 年 11 月起修改原作原始碼，將其移植到 Minecraft 1.20.1 與 RealTrainMod:Reborn。

## 日本語

本プロジェクトは Kai-Z-JP 氏の [ATSAssistMod](https://github.com/Kai-Z-JP/ATSAssistMod) をもとに、原作の GPL-3.0 ライセンスに基づいてソースコードを改変し、ATSAssistMod 1.8.0-rc.2 を Minecraft 1.20.1 に移植して、[RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn)（RTMR）のアドオンとして使えるようにしたものです。移植版に関する不具合は本プロジェクトの [Issues](https://github.com/C-TREC/RTMR-ATSAssistMod/issues) へお寄せください。

ATSAssistMod は RTM の線路に地上子を設置し、ATC、TASC、ATO、保安装置を構成できる MOD です。IFTTT ブロック、車上保安装置切替器、アドオンのスクリプト向け API（`jp.kaiz.atsassistmod.api`）も含みます。ゲーム内の動作は原作の 1.7.10 版と同じで、NBT、パケット、翻訳キーも原作のものを使っています。

### 動作環境

Minecraft 1.20.1 に、RealTrainMod:Reborn 0.3.6-beta 以降と Architectury API 9.2.14 以降が必要です。Fabric 版は Fabric Loader 0.15.11 以降と Fabric API 0.92.3+1.20.1、Forge 版は Forge 47 が必要です。サーバーとクライアントの両方に導入してください。

### ダウンロードと導入

[Releases](https://github.com/C-TREC/RTMR-ATSAssistMod/releases) からローダーに合った jar（`ATSAssistMod-fabric-1201-*.jar` または `ATSAssistMod-forge-1201-*.jar`）をダウンロードし、`mods` フォルダーに入れてください。

1.7.10 や 1.12.2 の古いワールドを RealTrainMod:Reborn で開くと、RTMR の変換機能が ATSAssistMod のブロックをいったんプレースホルダーとして保存します。本 MOD を導入すると、チャンクの読み込み時に設定ごと自動で復元されます。チェスト、額縁、ドロップアイテム、エンダーチェスト、プレイヤーのインベントリにあるプレースホルダーアイテムも復元されます。変換の前には必ずワールドのバックアップを取ってください。

### 原作との違い

Minecraft 1.20.1 と RTMR に合わせるために必要な変更と、後述する列車の制御方法以外、ゲームの動作は変えていません。主な違いは次のとおりです。登録名は小文字になりました（`atsassistmod:groundunit` など）。パケットはサーバーのメインスレッドで処理します。コンパレーターがブロックエンティティを読めない場合はクラッシュせず 0 を返します。IFTTT の SetBlock は、対応するブロックがない古い数値 ID ではブロックを置きません。どのプレイヤーでもパケットで地上子を設定できること、IFTTT の JavaScript がサーバーで実行されることは原作のままです。信頼できるサーバーでのみ使用してください。

ATC、TASC、ATO、列車保安装置は運転士のマスコンを直接動かさず、RealTrainMod:Reborn の列車自動制御チャンネルで指令を出し、RTMR がマスコンとまとめます。保安装置と非常ブレーキボタンは保護チャンネル、ATO と TASC は自動運転チャンネルを使います。原作は RTM の既定ノッチ表のノッチ（B4、B7、P5 など）を固定で使っていましたが、各車両自身のノッチ表で換算するようにしたので、段数の異なる列車でも正しくブレーキが掛かります。速度予告と TASC は、必要な減速度が原作と同じしきい値を超えるとブレーキを掛け始め、以後は B4～EB を切り替えるのではなく必要な減速度をそのまま指令します。TASC で停車した後は、運転士がマスコンを動かすまでブレーキを保持します。非常ブレーキボタンは、列車が停止して運転士がマスコンを非常ブレーキに入れるまで保持されます。実物の主幹制御器はマスコンとして扱います。

ATO は ATO 制限速度より 1 km/h 低い速度を目標に、RTMR の細かい力行段で定速運転します。走行抵抗（平坦線の転がり抵抗、勾配）を常に測り、必要な加速度に最も近い力行段を選ぶので、平坦線や上り勾配では力行を保ったまま走り、原作のように全力力行と惰行を繰り返すことはありません。RTM のブレーキは勾配を考慮しないため、下り勾配では惰行と弱いブレーキを交互に使い、緩解の回数をできるだけ減らします。速度予告、TASC、ATO のブレーキは、途中で必要な減速度が小さくなっても惰行に緩解せず最も弱いブレーキ段まで弱め、予告速度に達するか列車が停止するまで保ちます。これらのブレーキは同じノッチの範囲内で細かい段により調整し、必要な減速度が現在のノッチから明らかに外れたときだけノッチを変え、弱める前には少しの間保持するので、二つのノッチの間を行き来して緩解音が繰り返し鳴ることはありません。TASC の停車時と停車後に保持するブレーキは B5 です（原作は B7）。減速中は必要な減速度が B5 に近づくように制御し、最後の 1 m で B5 にしたときに停止位置へ止まるようにしています。TASC の距離は列車が地上子に実際に触れた位置から数えるので、検知のタイミングによって 1 tick 分の走行距離が抜けることはありません。

### ビルド

JDK 17 が必要です。まず [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn) のタグ `v0.3.6-beta` を取得して `./gradlew build` でビルドし、本プロジェクトと同じ階層の `RealTrainMod-Reborn` フォルダーに置いてください。別の場所に置く場合は `local.properties` に `rtm_dir=<パス>` を書きます。その後 `./gradlew build` を実行すると、jar が `fabric/build/libs` と `forge/build/libs` に出力されます。

### ライセンス

GPL-3.0 です。詳しくは [LICENSE](LICENSE) をご覧ください。原作 ATSAssistMod の著作権は Kaiz_JP に帰属します。本プロジェクトは 2026 年 11 月から原作のソースコードを改変し、Minecraft 1.20.1 と RealTrainMod:Reborn に移植しています。

## English

This project is based on Kai-Z-JP's [ATSAssistMod](https://github.com/Kai-Z-JP/ATSAssistMod) and modifies its source under the GPL-3.0 license the original is released under, porting ATSAssistMod 1.8.0-rc.2 to Minecraft 1.20.1 as an add-on for [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn) (RTMR). Please report problems with this port in this project's [Issues](https://github.com/C-TREC/RTMR-ATSAssistMod/issues).

ATSAssistMod places ground units on RTM lines to build ATC, TASC, ATO and train protection systems. It also adds the IFTTT block, the train protection selector and an API for pack scripts (`jp.kaiz.atsassistmod.api`). In-game behaviour is the same as the original 1.7.10 version, and the NBT, packets and translation keys are unchanged.

### Requirements

Minecraft 1.20.1 with RealTrainMod:Reborn 0.3.6-beta or later and Architectury API 9.2.14 or later. The Fabric build needs Fabric Loader 0.15.11 or later and Fabric API 0.92.3+1.20.1; the Forge build needs Forge 47. Install it on both the server and the client.

### Download and installation

Download the jar for your loader (`ATSAssistMod-fabric-1201-*.jar` or `ATSAssistMod-forge-1201-*.jar`) from [Releases](https://github.com/C-TREC/RTMR-ATSAssistMod/releases) and put it in the `mods` folder.

When RealTrainMod:Reborn opens an old 1.7.10 or 1.12.2 world, its converter keeps ATSAssistMod blocks as placeholders. With this mod installed they are restored, settings included, when their chunks load. Placeholder items in chests, item frames, dropped items, ender chests and player inventories are restored as well. Always back up a world before converting it.

### Differences from the original

Apart from the changes Minecraft 1.20.1 and RTMR require and the way trains are controlled, described below, gameplay is unchanged. Registry names are now lower case (`atsassistmod:groundunit` and so on), packets are handled on the server thread, a comparator that cannot read the block entity returns 0 instead of crashing the game, and the IFTTT SetBlock action does not place anything for an old numeric ID that has no matching block. As in the original, any player can configure ground units through the packet and IFTTT JavaScript runs on the server, so use the mod only on servers you trust.

ATC, TASC, ATO and the train protection systems no longer move the driver's lever. They send commands on RealTrainMod:Reborn's train control channels, and RTMR combines them with the lever: the train protection systems and the emergency brake button use protection channels, ATO and TASC use automatic channels. The original used fixed notches of RTM's default notch table (B4, B7, P5 and so on); these are now converted on each car's own table, so trains with a different number of notches brake correctly. Speed notices and TASC start braking once the needed deceleration passes the same threshold as in the original, and from then on ask for exactly that deceleration instead of switching between B4 and EB. After a TASC stop the brake is held until the driver moves the lever, and the emergency brake button holds until the train has stopped and the driver has moved the lever to the emergency notch. A hardware master controller acts as the driver's lever.

ATO holds a target of the ATO speed limit minus 1 km/h on RealTrainMod:Reborn's fine power steps. It keeps measuring the running resistance (rolling resistance on the level, the gradient on a slope) and picks the power step closest to what is needed, so on the level and uphill the train runs with power on instead of switching between full power and coasting as in the original. RTM's brakes ignore the gradient, so downhill ATO alternates between coasting and a light brake and releases the brake as seldom as possible. When a speed notice, TASC or ATO is braking and the needed deceleration becomes small, the brake is eased to the lowest step rather than released to coasting, until the notice speed is reached or the train stops. These brakes are adjusted on the fine steps within the current notch and change notch only when the needed deceleration is clearly outside it, holding a moment before getting lighter, so they do not jump between two notches and repeat the brake release sound. TASC stops and holds the train with B5 (B7 in the original); while braking it steers the needed deceleration towards that of B5, so that B5, taken for the last metre, stops the train on the stop position. The TASC distance is counted from where the train actually touched the ground unit, so the detection no longer loses one tick of travel.

### Building

JDK 17 is required. Check out [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn) at tag `v0.3.6-beta`, build it with `./gradlew build` and place it in a `RealTrainMod-Reborn` folder next to this project, or set `rtm_dir=<path>` in `local.properties`. Then run `./gradlew build`; the jars are written to `fabric/build/libs` and `forge/build/libs`.

### License

GPL-3.0; see [LICENSE](LICENSE). The original ATSAssistMod is copyright Kaiz_JP. This project has modified the original source since November 2026 to port it to Minecraft 1.20.1 and RealTrainMod:Reborn.
