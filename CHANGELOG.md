# Changelog

## [0.16.0](https://github.com/NeoEmo/OracleFX/compare/v0.15.0...v0.16.0) (2026-12-29)


### Features

* derive deterministic yes/no variant from ordered triple ([#175](https://github.com/NeoEmo/OracleFX/issues/175)) ([8d70a7d](https://github.com/NeoEmo/OracleFX/commit/8d70a7d1cad20833a2f9af9bc25b7d135e713286))
* **launcher:** expose production lifecycle logging entrypoints ([#177](https://github.com/NeoEmo/OracleFX/issues/177)) ([84ae73f](https://github.com/NeoEmo/OracleFX/commit/84ae73f9ec4e7e72056c22e26d626167e30f7a82))
* **logging:** add local file logging service ([#174](https://github.com/NeoEmo/OracleFX/issues/174)) ([0afce95](https://github.com/NeoEmo/OracleFX/commit/0afce950fdc03aac5cf0a062c284991ed7a968cc))
* **logging:** wire local logging into lifecycle and events ([#174](https://github.com/NeoEmo/OracleFX/issues/174)) ([693e5c4](https://github.com/NeoEmo/OracleFX/commit/693e5c43eb80fcd3ff02fb5b2dca66079c72130e))
* **smoke:** add FullApplicationScenario and full-smoke target ([#177](https://github.com/NeoEmo/OracleFX/issues/177)) ([710dceb](https://github.com/NeoEmo/OracleFX/commit/710dceb2ba98e190044635eade49122676db3670))
* stage 14 — local logging, [#158](https://github.com/NeoEmo/OracleFX/issues/158) remainder and full-smoke log ([a33d6a5](https://github.com/NeoEmo/OracleFX/commit/a33d6a5f6fca0305c3dbb4525a2c66ec3c3dc6a6))


### Bug Fixes

* block ambient events while user name window is open ([#175](https://github.com/NeoEmo/OracleFX/issues/175)) ([f1f2a0c](https://github.com/NeoEmo/OracleFX/commit/f1f2a0c12442f1ecba056e63e42cb7074683b305))
* **content:** narrow H2 content read error handling ([#176](https://github.com/NeoEmo/OracleFX/issues/176)) ([1119e96](https://github.com/NeoEmo/OracleFX/commit/1119e9667fffd916cd68d16fbb44da16dd31e73d))
* **content:** reuse single H2 repository from startup ([#176](https://github.com/NeoEmo/OracleFX/issues/176)) ([4ab7cc1](https://github.com/NeoEmo/OracleFX/commit/4ab7cc1eec662b12cc47e333a827feef9e20b5c7))
* deduplicate launch error handling and redact failures ([#173](https://github.com/NeoEmo/OracleFX/issues/173)) ([489b5d6](https://github.com/NeoEmo/OracleFX/commit/489b5d6d22f0e93ad6d7a25cfb4caa2d2b5b0272))
* simplify controller settings and reading logging ([#173](https://github.com/NeoEmo/OracleFX/issues/173)) ([a71f9ac](https://github.com/NeoEmo/OracleFX/commit/a71f9acea6fce284347323fcb20d9881a3040692))
* use atomic reference for app log facade ([#173](https://github.com/NeoEmo/OracleFX/issues/173)) ([dcc9fd8](https://github.com/NeoEmo/OracleFX/commit/dcc9fd8bf96656778a25ab0885d167d95304637d))


### Documentation

* add stage 14 roadmap and close [#158](https://github.com/NeoEmo/OracleFX/issues/158)/[#16](https://github.com/NeoEmo/OracleFX/issues/16) debt items ([#178](https://github.com/NeoEmo/OracleFX/issues/178)) ([1d18db6](https://github.com/NeoEmo/OracleFX/commit/1d18db63defc20f63e890539675d654cd94e920a))
* document full-smoke workflow and PR log rule ([#177](https://github.com/NeoEmo/OracleFX/issues/177)) ([1013f50](https://github.com/NeoEmo/OracleFX/commit/1013f50b1646b4df7f1be9bc3853e8be6a8d5ff9))
* document stage 14 logging, [#158](https://github.com/NeoEmo/OracleFX/issues/158) fixes and QA workflow ([#178](https://github.com/NeoEmo/OracleFX/issues/178)) ([ad09a2e](https://github.com/NeoEmo/OracleFX/commit/ad09a2e551b58b656372155617a710edbfcc4ecb))

## [0.15.0](https://github.com/NeoEmo/OracleFX/compare/v0.14.0...v0.15.0) (2026-12-28)


### Features

* persist active deck in application settings ([#163](https://github.com/NeoEmo/OracleFX/issues/163)) ([6faaa32](https://github.com/NeoEmo/OracleFX/commit/6faaa32949d2f492612026267cdecd6c155e3b53))
* prevent occupied reading button pairs in settings ([#164](https://github.com/NeoEmo/OracleFX/issues/164)) ([0376604](https://github.com/NeoEmo/OracleFX/commit/0376604a15ea1c373aa51f20f3c27f7bbed94e83))
* reject duplicate reading button bindings ([#164](https://github.com/NeoEmo/OracleFX/issues/164)) ([bac41d0](https://github.com/NeoEmo/OracleFX/commit/bac41d06ffc4e145afd391b926b7c0b26a1f5025))
* restore and save active deck in reading flow ([#163](https://github.com/NeoEmo/OracleFX/issues/163)) ([76f4779](https://github.com/NeoEmo/OracleFX/commit/76f4779bfa8f4698ccc660d7fdaa3820c2aeabdc))
* stage 13 — cleanup, active deck persistence and unique button bindings ([694aa9e](https://github.com/NeoEmo/OracleFX/commit/694aa9e2f73f956268c272a0b3e57cd2390d961d))


### Bug Fixes

* address stage 13 settings review findings ([#161](https://github.com/NeoEmo/OracleFX/issues/161)) ([24cf2fb](https://github.com/NeoEmo/OracleFX/commit/24cf2fba8d8e59e9cfa2a0ffee6f90cc4b5a62b5))
* guard active deck scenario parameters for sonar ([#161](https://github.com/NeoEmo/OracleFX/issues/161)) ([ed92e9e](https://github.com/NeoEmo/OracleFX/commit/ed92e9e5133fc6367584c9d98a1eb3de9e8c45ad))
* skip unchanged active deck save and share smoke harness ([#161](https://github.com/NeoEmo/OracleFX/issues/161)) ([fe0607f](https://github.com/NeoEmo/OracleFX/commit/fe0607f648f547d8e283048dcc5f2cd6d727279d))


### Documentation

* document cursor pixel comparison behavior ([#166](https://github.com/NeoEmo/OracleFX/issues/166)) ([df3f783](https://github.com/NeoEmo/OracleFX/commit/df3f783948f4feebf2618e13fca341a28e3f5105))
* document stage 13 active deck and unique bindings ([#165](https://github.com/NeoEmo/OracleFX/issues/165)) ([ab3dfb1](https://github.com/NeoEmo/OracleFX/commit/ab3dfb17c08c0fd3a2cbf2f3a5a647bfc77e8aef))
* record stage 13 completion in roadmap ([#165](https://github.com/NeoEmo/OracleFX/issues/165)) ([cb73b6a](https://github.com/NeoEmo/OracleFX/commit/cb73b6a1e00b566a8a900c0f26ad44ca60b1c24c))
* remove deprecated canvas face cluster references ([#162](https://github.com/NeoEmo/OracleFX/issues/162)) ([7bd3e42](https://github.com/NeoEmo/OracleFX/commit/7bd3e42d0aa1f84fbcccc877d0883a533e383568))

## [0.14.0](https://github.com/NeoEmo/OracleFX/compare/v0.13.0...v0.14.0) (2026-12-28)


### Features

* add DETAILED ambient spider event ([#152](https://github.com/NeoEmo/OracleFX/issues/152)) ([038506c](https://github.com/NeoEmo/OracleFX/commit/038506c6805fb2f0b0f5740b14bcf0f40c509f90))
* add engine sdk deck and reading descriptors ([#149](https://github.com/NeoEmo/OracleFX/issues/149)) ([0808c1e](https://github.com/NeoEmo/OracleFX/commit/0808c1ef1f3a9401f7c346dacb69799c1233de50))
* add engine.pipe unified asset pipeline and generators ([#147](https://github.com/NeoEmo/OracleFX/issues/147)) ([ccc05b7](https://github.com/NeoEmo/OracleFX/commit/ccc05b7f4fe13d2225a67a5c906c3c6d07d248ab))
* add engine.scene geometry, palette and brush primitives ([#148](https://github.com/NeoEmo/OracleFX/issues/148)) ([5a5a855](https://github.com/NeoEmo/OracleFX/commit/5a5a855eda5e71c48aa45d3e3c5a6eba0d4a617f))
* add engine.scene layers, shapes and runtime engine ([#148](https://github.com/NeoEmo/OracleFX/issues/148)) ([cfac704](https://github.com/NeoEmo/OracleFX/commit/cfac7043f34f8f4465790f411e547979a43f8981))
* add interactive scene toggles and two-column animations layout ([#151](https://github.com/NeoEmo/OracleFX/issues/151)) ([a78113e](https://github.com/NeoEmo/OracleFX/commit/a78113e5c80436204adfc498e944b3d7c1421130))
* add mandatory user name introduction and settings field ([#143](https://github.com/NeoEmo/OracleFX/issues/143)) ([3af28ab](https://github.com/NeoEmo/OracleFX/commit/3af28abeca7989a585dba8a2db3a5cd320dfe922))
* add Oracle scene interactions, comet and mini-dialogues ([#151](https://github.com/NeoEmo/OracleFX/issues/151)) ([bb101d4](https://github.com/NeoEmo/OracleFX/commit/bb101d488ccf9ac4c699b90842043e661e6c0ed5))
* add reading registry and button bindings ([#142](https://github.com/NeoEmo/OracleFX/issues/142)) ([5455f8a](https://github.com/NeoEmo/OracleFX/commit/5455f8a5fe75cccbc64f9e21723cc79cb14485b3))
* add user name setting and {name} placeholder ([#143](https://github.com/NeoEmo/OracleFX/issues/143)) ([ad4d7ea](https://github.com/NeoEmo/OracleFX/commit/ad4d7ea010ba1b0ddab4cef3a6028cba43e33f5c))
* add yes/no glossary seed and H2 content repository ([#145](https://github.com/NeoEmo/OracleFX/issues/145)) ([fd45dbe](https://github.com/NeoEmo/OracleFX/commit/fd45dbeffdbabb21d5c52d19076cdfbbb9966bb0))
* add yes/no reading flow with history and localization ([#145](https://github.com/NeoEmo/OracleFX/issues/145)) ([9a81968](https://github.com/NeoEmo/OracleFX/commit/9a819680613a84547e18b171c9296b47bad1742e))
* configure and route reading buttons ([#142](https://github.com/NeoEmo/OracleFX/issues/142)) ([29e047a](https://github.com/NeoEmo/OracleFX/commit/29e047acefcc44d334695481efd0a4ff89ae34e3))
* merge reading buttons configuration ([#142](https://github.com/NeoEmo/OracleFX/issues/142)) ([da8b8a2](https://github.com/NeoEmo/OracleFX/commit/da8b8a2f403975b67a56e29bbe5474d15d8b9a5e))
* merge unified daily content and history readingId ([#144](https://github.com/NeoEmo/OracleFX/issues/144)) ([4912299](https://github.com/NeoEmo/OracleFX/commit/4912299231d3de2da710ecdc3534275d912c8bb6))
* merge user name flow ([#143](https://github.com/NeoEmo/OracleFX/issues/143)) ([82d9b92](https://github.com/NeoEmo/OracleFX/commit/82d9b9214ea5962abb18e782b921f9ed03425a3e))
* merge yes/no reading and H2 content storage ([#145](https://github.com/NeoEmo/OracleFX/issues/145)) ([e459c29](https://github.com/NeoEmo/OracleFX/commit/e459c297bf1e0bb201c78ed3d122589afff2eb92))
* persist readingId in history and restore daily readings ([#144](https://github.com/NeoEmo/OracleFX/issues/144)) ([beb9be4](https://github.com/NeoEmo/OracleFX/commit/beb9be402840b17c35c66dff679af36b3fce25f6))
* stages 10-12 — QoL readings, drawing engine and interactive Oracle ([0ce4478](https://github.com/NeoEmo/OracleFX/commit/0ce4478d1ed81c1db5ddfd95d23f2d4a24629455))
* unify daily reading content and five sections ([#144](https://github.com/NeoEmo/OracleFX/issues/144)) ([558ccb2](https://github.com/NeoEmo/OracleFX/commit/558ccb26ebf65dc68e1ac6a239ded82b5c7f06e9))
* validate engine sdk descriptors ([#149](https://github.com/NeoEmo/OracleFX/issues/149)) ([bb7f467](https://github.com/NeoEmo/OracleFX/commit/bb7f467df342e31341eeb0efe0b28db6b6c71246))


### Bug Fixes

* address asset pipeline CLI and generator review findings ([#139](https://github.com/NeoEmo/OracleFX/issues/139)) ([a59734a](https://github.com/NeoEmo/OracleFX/commit/a59734ac806e5f27002f8425882f659d70e5284e))
* address sonar reliability and security findings ([#156](https://github.com/NeoEmo/OracleFX/issues/156)) ([b68aece](https://github.com/NeoEmo/OracleFX/commit/b68aece01f8eaff441ead542ef52d6dd2c8af9e8))
* address stage 12 interaction review findings ([#140](https://github.com/NeoEmo/OracleFX/issues/140)) ([1168b4e](https://github.com/NeoEmo/OracleFX/commit/1168b4e90825e22b5dc5fd9c93033a40255798a0))
* harden yes/no content, validation and domain routing ([#138](https://github.com/NeoEmo/OracleFX/issues/138)) ([1d51f64](https://github.com/NeoEmo/OracleFX/commit/1d51f6429d66dc78668f76ccf558b0e367d66957))
* merge stage 10 code-review fixes ([#138](https://github.com/NeoEmo/OracleFX/issues/138)) ([e39a2a8](https://github.com/NeoEmo/OracleFX/commit/e39a2a88dc03aeb830edcdc4e613488307eceb6b))
* polish modal windows, palette tokens and placeholder punctuation ([#138](https://github.com/NeoEmo/OracleFX/issues/138)) ([0b3908f](https://github.com/NeoEmo/OracleFX/commit/0b3908f402f599d6069214082cf6c3db4013f47b))


### Documentation

* add 3 future steps ([b7da22f](https://github.com/NeoEmo/OracleFX/commit/b7da22ffca3d51f4d14f060c24724d28e85863f2))
* add Dynamic and sonar badges ([30e7503](https://github.com/NeoEmo/OracleFX/commit/30e75036630f25cbc774f445dc55897d25d4143e))
* add post-stage refactoring ideas to roadmap ([#157](https://github.com/NeoEmo/OracleFX/issues/157)) ([d30ec36](https://github.com/NeoEmo/OracleFX/commit/d30ec366fb8b12b6a38f82c269605fe9b912d424))
* add PR [#156](https://github.com/NeoEmo/OracleFX/issues/156) review follow-up to roadmap ([#158](https://github.com/NeoEmo/OracleFX/issues/158)) ([48d6f14](https://github.com/NeoEmo/OracleFX/commit/48d6f14698a6e6eea4c490b517e0a7560fa1ffc2))
* align stage 12 glossary and key binding counts ([#140](https://github.com/NeoEmo/OracleFX/issues/140)) ([51c2ce3](https://github.com/NeoEmo/OracleFX/commit/51c2ce3f195fb49b40200c94a4c3d6616eb79921))
* describe unified daily content and history readingId ([#144](https://github.com/NeoEmo/OracleFX/issues/144)) ([8a6638f](https://github.com/NeoEmo/OracleFX/commit/8a6638f28eb4089a034adb6caf1560543e2ae7dd))
* document interactive scene and graphics toggles ([#151](https://github.com/NeoEmo/OracleFX/issues/151)) ([644bc2e](https://github.com/NeoEmo/OracleFX/commit/644bc2eba20e2311b6a0059ecdef48e2796cc026))
* document stage 10 review fixes ([#138](https://github.com/NeoEmo/OracleFX/issues/138)) ([1b7d625](https://github.com/NeoEmo/OracleFX/commit/1b7d625c03ecd9fe193b4752fde82b5f2000f4fb))
* document stage 12 ambient spider and toggles ([#152](https://github.com/NeoEmo/OracleFX/issues/152)) ([e1c100e](https://github.com/NeoEmo/OracleFX/commit/e1c100e7d0e349557606c60e96551bdebdad89e4))
* explain in-fx settings snapshot for ui smoke ([#140](https://github.com/NeoEmo/OracleFX/issues/140)) ([1ec386a](https://github.com/NeoEmo/OracleFX/commit/1ec386a6e07946990ae8c9643ec445ff864e4135))
* finalize stage 10 documentation and roadmap ([#146](https://github.com/NeoEmo/OracleFX/issues/146)) ([13b4b9f](https://github.com/NeoEmo/OracleFX/commit/13b4b9fe7a2e225c76f13066ed4ecc5098ccbc34))
* merge stage 10 documentation and roadmap ([#146](https://github.com/NeoEmo/OracleFX/issues/146)) ([c56150a](https://github.com/NeoEmo/OracleFX/commit/c56150a096b72a26c7244b726893d8b884cd0af2))
* refresh stack, roadmap and agent instructions after stage 9 ([9266b1b](https://github.com/NeoEmo/OracleFX/commit/9266b1b28b775ddabfa7107de556823edcca9ba4))
* unify stage 10-12 documentation in WiP ([15ca63a](https://github.com/NeoEmo/OracleFX/commit/15ca63aec5cb99173a1734a4ffdacac41343cc96))
* update stage 11 asset pipeline references ([#139](https://github.com/NeoEmo/OracleFX/issues/139)) ([d5cae37](https://github.com/NeoEmo/OracleFX/commit/d5cae372bb3067d82241924b00c0d8791a512da2))
* документировать engine-пакеты и контрольный кадр сцены ([#150](https://github.com/NeoEmo/OracleFX/issues/150)) ([7721d0d](https://github.com/NeoEmo/OracleFX/commit/7721d0dcbdf730aafae711ae0b3915618245cf92))
* обновить ROADMAP этапа 11 и будущих планов ([#150](https://github.com/NeoEmo/OracleFX/issues/150)) ([7f1e9c3](https://github.com/NeoEmo/OracleFX/commit/7f1e9c30d3522f2b335a2bd2a43842c77fc4448b))

## [0.13.0](https://github.com/NeoEmo/OracleFX/compare/v0.12.0...v0.13.0) (2026-12-26)


### Features

* add detailed canvas oracle speech bubble ([#133](https://github.com/NeoEmo/OracleFX/issues/133)) ([e9e1e78](https://github.com/NeoEmo/OracleFX/commit/e9e1e78605c9f5f98c9159dc44349f5e910b2c18))
* add oracle speech bubble and replace chat text area ([#132](https://github.com/NeoEmo/OracleFX/issues/132)) ([4c119b7](https://github.com/NeoEmo/OracleFX/commit/4c119b720e39d1b990d32346cbf792915eec7395))
* review fixes, UiSmoke refactor and Oracle speech bubble ([#128](https://github.com/NeoEmo/OracleFX/issues/128)) ([f473077](https://github.com/NeoEmo/OracleFX/commit/f4730777aa7b132bd0c359077a27e3b01f903a3f))


### Bug Fixes

* address sonar nullability findings for speech bubble ([#133](https://github.com/NeoEmo/OracleFX/issues/133)) ([3f16755](https://github.com/NeoEmo/OracleFX/commit/3f16755e3a8da29c6444fab07b1da8895c2f8727))
* reorder graphics settings and improve keyboard export navigation ([#129](https://github.com/NeoEmo/OracleFX/issues/129)) ([82e814e](https://github.com/NeoEmo/OracleFX/commit/82e814e82516ab7f09fcc494cf9ec14bb41d9edb))
* reposition magic copy and question badges ([#129](https://github.com/NeoEmo/OracleFX/issues/129)) ([b6ed525](https://github.com/NeoEmo/OracleFX/commit/b6ed525877d0d20d505810d4798a48c47451a55d))
* stabilize settings scroll focus and ui smoke assertions ([#129](https://github.com/NeoEmo/OracleFX/issues/129)) ([8f0024a](https://github.com/NeoEmo/OracleFX/commit/8f0024a54786abc0573adcded0be3d876a1ace89))


### Documentation

* document ui smoke refactor and oracle speech bubble ([#134](https://github.com/NeoEmo/OracleFX/issues/134)) ([33fac2c](https://github.com/NeoEmo/OracleFX/commit/33fac2c65263aae41e189b2fb0fa86d608b7e664))
* reflect merged stage 8 and PR [#135](https://github.com/NeoEmo/OracleFX/issues/135) in roadmap ([#134](https://github.com/NeoEmo/OracleFX/issues/134)) ([6cf2671](https://github.com/NeoEmo/OracleFX/commit/6cf267184b2c2728fd85028697c7310a0b32e206))

## [0.12.0](https://github.com/NeoEmo/OracleFX/compare/v0.11.0...v0.12.0) (2026-12-26)


### Features

* add card animation and smooth scroll settings ([#116](https://github.com/NeoEmo/OracleFX/issues/116)) ([0be243b](https://github.com/NeoEmo/OracleFX/commit/0be243b81e3e554cc6073c368c7e17bc67e71780))
* add custom text cursor and read-only selection policy ([#115](https://github.com/NeoEmo/OracleFX/issues/115)) ([03b3c1d](https://github.com/NeoEmo/OracleFX/commit/03b3c1de8572072086961437d89a5f05d8fdbb22))
* add oracle animation and magic button levitation toggles ([#120](https://github.com/NeoEmo/OracleFX/issues/120)) ([10498d3](https://github.com/NeoEmo/OracleFX/commit/10498d306386d95665fecdf3ed3cbb10806fc8d2))
* add oracle variant setting and detailed canvas renderer ([#122](https://github.com/NeoEmo/OracleFX/issues/122)) ([ccdbe0b](https://github.com/NeoEmo/OracleFX/commit/ccdbe0b212b000aaabd8c1ac28bf7f7f9585f843))
* add prediction copy and txt export ([#119](https://github.com/NeoEmo/OracleFX/issues/119)) ([0dbfa9c](https://github.com/NeoEmo/OracleFX/commit/0dbfa9cd5fb371f41541ae772de8ca56403aa3bb))
* add reading history storage, window and clear action ([#118](https://github.com/NeoEmo/OracleFX/issues/118)) ([81eb8f5](https://github.com/NeoEmo/OracleFX/commit/81eb8f59254bb0c8d6d4aaec2f26969839164d4a))
* add startup pipeline and loading splash screen ([#123](https://github.com/NeoEmo/OracleFX/issues/123)) ([e08bf4b](https://github.com/NeoEmo/OracleFX/commit/e08bf4bcb70847bbaa4003670960fdaef25f652f))
* add typing speed setting and live typewriter interval ([#117](https://github.com/NeoEmo/OracleFX/issues/117)) ([c327492](https://github.com/NeoEmo/OracleFX/commit/c32749286dd467921e1bf10cc4d898748379327e))
* add window modes, presets and F11 fullscreen toggle ([#121](https://github.com/NeoEmo/OracleFX/issues/121)) ([9c5a94d](https://github.com/NeoEmo/OracleFX/commit/9c5a94d37fcf3997e1364fdaf30b4d6a4b02e312))
* merge typing speed setting ([#117](https://github.com/NeoEmo/OracleFX/issues/117)) ([2107198](https://github.com/NeoEmo/OracleFX/commit/2107198d1a002a4924058fdb7f9762f8512624ba))
* stage 8 — history, settings, export, cursors, window modes, detailed Oracle and loading screen ([#114](https://github.com/NeoEmo/OracleFX/issues/114)) ([a3858c0](https://github.com/NeoEmo/OracleFX/commit/a3858c059a4690db54cb164c00f2361710e2ba0a))


### Bug Fixes

* apply window mode only when window setting changes ([#121](https://github.com/NeoEmo/OracleFX/issues/121)) ([9d5408e](https://github.com/NeoEmo/OracleFX/commit/9d5408ee181821879e1fd71b3e31320822050bbb))
* refresh history selection and hide main magic buttons over history ([#118](https://github.com/NeoEmo/OracleFX/issues/118)) ([1cfa372](https://github.com/NeoEmo/OracleFX/commit/1cfa372f96114bfd7811609a8a107334e386e77d))
* resolve SonarCloud reliability and security findings ([#114](https://github.com/NeoEmo/OracleFX/issues/114)) ([9535427](https://github.com/NeoEmo/OracleFX/commit/95354273527770946757804afd5b066f1c2fc3e2))
* stop oracle blip speech when any typing is skipped ([#117](https://github.com/NeoEmo/OracleFX/issues/117)) ([2b619ca](https://github.com/NeoEmo/OracleFX/commit/2b619ca438fdfb40a77f4499af9dc833b5137f0d))


### Documentation

* update roadmap for stage 8 ([#114](https://github.com/NeoEmo/OracleFX/issues/114)) ([aa7c9c8](https://github.com/NeoEmo/OracleFX/commit/aa7c9c812634ad1b93f40876b0b67588d7fba413))

## [0.11.0](https://github.com/NeoEmo/OracleFX/compare/v0.10.0...v0.11.0) (2026-12-26)


### Features

* add configurable key bindings and controls tab ([#105](https://github.com/NeoEmo/OracleFX/issues/105)) ([848a2dc](https://github.com/NeoEmo/OracleFX/commit/848a2dc654d8fbb8c313ecced76f361885276a83))
* add magic buttons and keyboard navigation in main window and menu ([#106](https://github.com/NeoEmo/OracleFX/issues/106)) ([3ed6c61](https://github.com/NeoEmo/OracleFX/commit/3ed6c618fd4588559da98037e4a71a3efcf05abe))
* add magic buttons and keyboard navigation in settings window ([#107](https://github.com/NeoEmo/OracleFX/issues/107)) ([72f7783](https://github.com/NeoEmo/OracleFX/commit/72f7783e9726789d1183234ab2293c9358c37b00))
* add menu and modal settings window shell ([#104](https://github.com/NeoEmo/OracleFX/issues/104)) ([1732de6](https://github.com/NeoEmo/OracleFX/commit/1732de6dcc6ede8bc7306464a584effc9f1448dc))
* add oracle speech toggle ([#108](https://github.com/NeoEmo/OracleFX/issues/108)) ([fbfdbac](https://github.com/NeoEmo/OracleFX/commit/fbfdbac139b768796f5d5108d123438bdecaa823))
* add particles toggle ([#109](https://github.com/NeoEmo/OracleFX/issues/109)) ([f27916a](https://github.com/NeoEmo/OracleFX/commit/f27916a50e391cffe83f4fd7e2dc2d9df308f05a))
* settings window, magic buttons and keyboard navigation ([#103](https://github.com/NeoEmo/OracleFX/issues/103)) ([d9df897](https://github.com/NeoEmo/OracleFX/commit/d9df897e3ce1e3d17706cc7a06bbbc62643810c6))


### Bug Fixes

* address settings and magic buttons review findings ([#110](https://github.com/NeoEmo/OracleFX/issues/110)) ([7272730](https://github.com/NeoEmo/OracleFX/commit/72727301017f9dee2fc204a58db7cdb43d3acefa))
* polish menu navigation and settings window chrome ([#110](https://github.com/NeoEmo/OracleFX/issues/110)) ([b7b93fe](https://github.com/NeoEmo/OracleFX/commit/b7b93fe12604081ff617be56245ac948cfc3e540))
* refine magic buttons and settings window after manual review ([#110](https://github.com/NeoEmo/OracleFX/issues/110)) ([ab4ef7e](https://github.com/NeoEmo/OracleFX/commit/ab4ef7e2f774c9d2fe8fb12f27ac42a454dd05b4))
* unused import ([4cfe6b3](https://github.com/NeoEmo/OracleFX/commit/4cfe6b3e5dc76e3b44e847280b92870608be38c6))
* use scene coordinates for magic button mouse hit-testing ([#110](https://github.com/NeoEmo/OracleFX/issues/110)) ([c2aef26](https://github.com/NeoEmo/OracleFX/commit/c2aef26a2342d623c285817b30a9cf2f592ccd92))


### Documentation

* clean up roadmap stage 3 and future ideas ([#97](https://github.com/NeoEmo/OracleFX/issues/97)) ([974d76a](https://github.com/NeoEmo/OracleFX/commit/974d76ac3bdc78bde5f0fff8147dcdc31a38ebb1))
* document settings, keyboard and particles features and verify e2e ([#110](https://github.com/NeoEmo/OracleFX/issues/110)) ([0850092](https://github.com/NeoEmo/OracleFX/commit/08500921729d4ecca189e75a47a362e832e32967))
* reflect menu navigation and settings window chrome in roadmap ([#110](https://github.com/NeoEmo/OracleFX/issues/110)) ([064b7ea](https://github.com/NeoEmo/OracleFX/commit/064b7ea1099edc6f10a43e505664cef3d22b7d87))
* update ROADMAP ([d8d1a05](https://github.com/NeoEmo/OracleFX/commit/d8d1a05a71e4accf9082a462d3f065a59cff5cea))
* update roadmap for final settings and magic buttons refinements ([#110](https://github.com/NeoEmo/OracleFX/issues/110)) ([ba50403](https://github.com/NeoEmo/OracleFX/commit/ba5040325b8b06137e9cd406bb6383b2c588bfce))
* update roadmap for settings and keyboard stage ([#110](https://github.com/NeoEmo/OracleFX/issues/110)) ([a3db28f](https://github.com/NeoEmo/OracleFX/commit/a3db28f8f222b190ccc30b9f0caf8f9644255973))

## [0.10.0](https://github.com/NeoEmo/OracleFX/compare/v0.9.0...v0.10.0) (2026-12-25)


### Features

* load localized catalogs and select random prediction variants ([#91](https://github.com/NeoEmo/OracleFX/issues/91)) ([e8172f9](https://github.com/NeoEmo/OracleFX/commit/e8172f9ee236f01f0d088953e86ad39dac321519))
* localize card faces and cache per language ([#96](https://github.com/NeoEmo/OracleFX/issues/96)) ([23f387b](https://github.com/NeoEmo/OracleFX/commit/23f387b88853cef63bcba928445f6b2fc09a9458))
* localize RU/EN content and randomize predictions ([b96e137](https://github.com/NeoEmo/OracleFX/commit/b96e13731a4fadae05d17ee12a8abc7f16ee132c))
* preserve reading variant indices across localization ([#96](https://github.com/NeoEmo/OracleFX/issues/96)) ([ecdbea0](https://github.com/NeoEmo/OracleFX/commit/ecdbea06626c6d842fc48c878a336818934ce122))
* randomize Oracle phrases per utterance and localize fallback ([#95](https://github.com/NeoEmo/OracleFX/issues/95)) ([801db11](https://github.com/NeoEmo/OracleFX/commit/801db119d59a0f94d32660073c4a8bd33c63cbc7))
* relocalize active reading and scene on language switch ([#96](https://github.com/NeoEmo/OracleFX/issues/96)) ([f4244fe](https://github.com/NeoEmo/OracleFX/commit/f4244fee4a509373d71b4de82a7c750b4f6cc559))
* store localized content fixtures in ru/en catalogs ([#91](https://github.com/NeoEmo/OracleFX/issues/91)) ([b35968a](https://github.com/NeoEmo/OracleFX/commit/b35968a8df35a790a8f3c64bb87ab6b1158dda7f))


### Bug Fixes

* apply localized-content review fixes ([#97](https://github.com/NeoEmo/OracleFX/issues/97)) ([e281de7](https://github.com/NeoEmo/OracleFX/commit/e281de77f52ef5cd1519f5878894fd38ddb554f7))


### Documentation

* document localized content and random variants ([#97](https://github.com/NeoEmo/OracleFX/issues/97)) ([a481992](https://github.com/NeoEmo/OracleFX/commit/a4819927fd79c7a268569fc6679b555aa34cfa87))

## [0.9.0](https://github.com/NeoEmo/OracleFX/compare/v0.8.1...v0.9.0) (2026-12-25)


### Features

* add card mockup generator and textless PNG assets ([#82](https://github.com/NeoEmo/OracleFX/issues/82)) ([f6a4513](https://github.com/NeoEmo/OracleFX/commit/f6a4513b9168a02cc314eb296f481351e97d733e))
* render card faces from PNG assets with mockup generator ([2936265](https://github.com/NeoEmo/OracleFX/commit/29362657d3593689fb9318ce31fcafb123abc413))
* render card faces from PNG assets with runtime labels ([#83](https://github.com/NeoEmo/OracleFX/issues/83)) ([841c211](https://github.com/NeoEmo/OracleFX/commit/841c2111f82430f691c46ab4d187e196c60d19d5))


### Documentation

* document PNG card faces and update roadmap ([#86](https://github.com/NeoEmo/OracleFX/issues/86)) ([091b7c1](https://github.com/NeoEmo/OracleFX/commit/091b7c168ae2784567b9c5430a4d85fef0fb754e))

## [0.8.1](https://github.com/NeoEmo/OracleFX/compare/v0.8.0...v0.8.1) (2026-12-25)


### Bug Fixes

* add UTF-8 BOM to distribution PowerShell scripts ([#61](https://github.com/NeoEmo/OracleFX/issues/61)) ([e4b5188](https://github.com/NeoEmo/OracleFX/commit/e4b518821ed5a9c429964c16929c0ef80b3e4790))
* **ci:** run Windows distribution checks with PowerShell 7 ([28305d5](https://github.com/NeoEmo/OracleFX/commit/28305d59846391a48a59b49ad703deaef4ca983f))
* repair Windows distribution verification (UTF-8 BOM and PowerShell 7) ([af170f7](https://github.com/NeoEmo/OracleFX/commit/af170f7a3d0c7598c12f7a7018d3c89ca81fae45))

## [0.8.0](https://github.com/NeoEmo/OracleFX/compare/v0.7.0...v0.8.0) (2026-12-24)


### Features

* add centralized ResourcePaths ([#70](https://github.com/NeoEmo/OracleFX/issues/70)) ([99ebd66](https://github.com/NeoEmo/OracleFX/commit/99ebd6689fb546c7d442f84a6dd2800b1953c40f))
* add transparent PNG cursor assets and generator ([#72](https://github.com/NeoEmo/OracleFX/issues/72)) ([e5f7c3e](https://github.com/NeoEmo/OracleFX/commit/e5f7c3ee6b2abbdec1be0f0bd908682f956afb49))
* apply global and interactive PNG cursor policy ([#72](https://github.com/NeoEmo/OracleFX/issues/72)) ([ae819c0](https://github.com/NeoEmo/OracleFX/commit/ae819c0e7befbbd05c7b27a4626e4192447f06e8))
* дистрибуция — релизные архивы Windows/Linux и SHA256 ([74e0d88](https://github.com/NeoEmo/OracleFX/commit/74e0d8877fcab3f0d153d8c09e12b12b3c7c74b7))
* рефакторинг этапа 6 — пакеты, палитра, курсоры и разгрузка UI ([9c114ee](https://github.com/NeoEmo/OracleFX/commit/9c114ee9f60c7648fbfc8c1e4e0248592dd51ad2))


### Bug Fixes

* address refactor stage review findings ([#67](https://github.com/NeoEmo/OracleFX/issues/67)) ([34496e4](https://github.com/NeoEmo/OracleFX/commit/34496e4a7f5662cc6804a64b86367b3c16e933f9))


### Documentation

* add distribution guide and roadmap status ([#64](https://github.com/NeoEmo/OracleFX/issues/64)) ([353d3cc](https://github.com/NeoEmo/OracleFX/commit/353d3cc3b1ef1868e2b684b98e44ac58103ff47d))
* align distribution guide with workflow and runtime layout ([#61](https://github.com/NeoEmo/OracleFX/issues/61), [#64](https://github.com/NeoEmo/OracleFX/issues/64)) ([401c88a](https://github.com/NeoEmo/OracleFX/commit/401c88aed36f92672b28108bf7526a4f5cfce3c2))
* describe controller decomposition in stack docs ([#74](https://github.com/NeoEmo/OracleFX/issues/74)) ([4379e54](https://github.com/NeoEmo/OracleFX/commit/4379e545ce76fdb9dd22bb00de735d9a0173f01a))
* document AppPalette and CSS palette contract ([#71](https://github.com/NeoEmo/OracleFX/issues/71)) ([012c5be](https://github.com/NeoEmo/OracleFX/commit/012c5becadda28b47c465fdd81a1af7cbb468b15))
* document audio.internal package ([#69](https://github.com/NeoEmo/OracleFX/issues/69)) ([aa2df6c](https://github.com/NeoEmo/OracleFX/commit/aa2df6c3652f0d7f902e2884e8da96a70d1586f3))
* document cursor assets and global cursor policy ([#72](https://github.com/NeoEmo/OracleFX/issues/72)) ([c8f4eee](https://github.com/NeoEmo/OracleFX/commit/c8f4eeecbb1141f06c86189538e42e1ec11bfa7c))
* document logic.service subpackages ([#68](https://github.com/NeoEmo/OracleFX/issues/68)) ([8a2da03](https://github.com/NeoEmo/OracleFX/commit/8a2da03ec8b06f2c3b2bbb39f3496e5c636efe9e))
* document ResourcePaths package ([#70](https://github.com/NeoEmo/OracleFX/issues/70)) ([a5dd8b1](https://github.com/NeoEmo/OracleFX/commit/a5dd8b159c31fe3ac4c19b395fb855707ac64069))
* update AGENTS.md ([20ce1c3](https://github.com/NeoEmo/OracleFX/commit/20ce1c30f7477c072f8feff4c9224808fe6f435b))
* wrap up refactor stage and verify ([#75](https://github.com/NeoEmo/OracleFX/issues/75)) ([480ebfa](https://github.com/NeoEmo/OracleFX/commit/480ebfa0b24616c357f097ef2a831526503e51f5))

## [0.7.0](https://github.com/NeoEmo/OracleFX/compare/v0.6.0...v0.7.0) (2026-12-23)


### Features

* add JavaFX music engine with fade and crossfade ([#56](https://github.com/NeoEmo/OracleFX/issues/56)) ([dc05ce8](https://github.com/NeoEmo/OracleFX/commit/dc05ce82fada70741c6176ab3465fbae23c4f023))
* add music playlist and fade logic ([#56](https://github.com/NeoEmo/OracleFX/issues/56)) ([344aada](https://github.com/NeoEmo/OracleFX/commit/344aada47873ddb00e7d38addab46d57f2684e52))
* add oracle blip resource and rhythm logic ([#55](https://github.com/NeoEmo/OracleFX/issues/55)) ([7cf5484](https://github.com/NeoEmo/OracleFX/commit/7cf54846c1194c6669a7b2035217c1c17af23209))
* add SFX abstraction and AudioClip engine ([#54](https://github.com/NeoEmo/OracleFX/issues/54)) ([93cf27e](https://github.com/NeoEmo/OracleFX/commit/93cf27e957e5a071ff2b46d9d214b8d2bef0300b))
* add sound settings preferences and external links ([#53](https://github.com/NeoEmo/OracleFX/issues/53)) ([b84268d](https://github.com/NeoEmo/OracleFX/commit/b84268d61339df09f596c68cb70cd1506e2c2575))
* add unified settings menu with sound controls and links ([#53](https://github.com/NeoEmo/OracleFX/issues/53)) ([d40ea63](https://github.com/NeoEmo/OracleFX/commit/d40ea63183a9e2a09936b1b484545ce4173b3a37))
* play oracle blips during oracle chat typing ([#55](https://github.com/NeoEmo/OracleFX/issues/55)) ([4354a66](https://github.com/NeoEmo/OracleFX/commit/4354a669ef0bce12b90fb2e4b6f3ff1aae3049e7))
* wire background music into app and UI smoke ([#56](https://github.com/NeoEmo/OracleFX/issues/56)) ([f7d5d21](https://github.com/NeoEmo/OracleFX/commit/f7d5d2173b5132797b51322a57923db30d3781e6))
* wire SFX engine into interface events ([#54](https://github.com/NeoEmo/OracleFX/issues/54)) ([eae309f](https://github.com/NeoEmo/OracleFX/commit/eae309f27f82a1a31ec3c5d20de17bd3ebe3fed0))
* звуковой движок, меню настроек, музыка и SFX ([7e40f35](https://github.com/NeoEmo/OracleFX/commit/7e40f355f16ba16c8608d5b2b371cffd025a3d83))


### Bug Fixes

* clamp settings menu after layout and stabilize UI smoke checks ([#52](https://github.com/NeoEmo/OracleFX/issues/52), [#56](https://github.com/NeoEmo/OracleFX/issues/56)) ([9c8e951](https://github.com/NeoEmo/OracleFX/commit/9c8e9515537cd9be934e2ca8697f31f133892d43))
* disable audio in packaged distribution smoke ([#57](https://github.com/NeoEmo/OracleFX/issues/57)) ([fa0e857](https://github.com/NeoEmo/OracleFX/commit/fa0e85784e7a40654eea312ddfd7e1418ad98e8e))
* fade card shuffle smoothly in flight ([#57](https://github.com/NeoEmo/OracleFX/issues/57)) ([6cb1250](https://github.com/NeoEmo/OracleFX/commit/6cb12501882ab5dce9be8978ccc182fb4979adaf))
* restore final newlines in message bundles ([#52](https://github.com/NeoEmo/OracleFX/issues/52)) ([56ac48a](https://github.com/NeoEmo/OracleFX/commit/56ac48a23bf1a57bed3582f7839a204d7e2dd829))
* unify fade scheduling and harden audio engine lifecycle ([#54](https://github.com/NeoEmo/OracleFX/issues/54), [#56](https://github.com/NeoEmo/OracleFX/issues/56), [#57](https://github.com/NeoEmo/OracleFX/issues/57)) ([55f7064](https://github.com/NeoEmo/OracleFX/commit/55f706408853bd66a304ca8fa261cdfb2d2ce27a))


### Documentation

* clarify SFX limits, lifecycle checks and music license action ([#54](https://github.com/NeoEmo/OracleFX/issues/54), [#57](https://github.com/NeoEmo/OracleFX/issues/57)) ([e2fe923](https://github.com/NeoEmo/OracleFX/commit/e2fe923672c399a7500e5ca1f0f4e33d762976e1))
* describe oracle blip speech ([#55](https://github.com/NeoEmo/OracleFX/issues/55)) ([db60f7f](https://github.com/NeoEmo/OracleFX/commit/db60f7fb6fb475bc07481df4228cda8ef4978863))
* describe settings menu and sound settings ([#53](https://github.com/NeoEmo/OracleFX/issues/53)) ([4d41aaf](https://github.com/NeoEmo/OracleFX/commit/4d41aaf195e054ed83a3c8e9227fcc83dbc7fdb0))
* describe SFX engine and sound events ([#54](https://github.com/NeoEmo/OracleFX/issues/54)) ([c58ec2c](https://github.com/NeoEmo/OracleFX/commit/c58ec2c2a2cb3d141925b023bebe631ddbe7028f))
* document sound layer, audio licenses and release policy ([#57](https://github.com/NeoEmo/OracleFX/issues/57)) ([429ad47](https://github.com/NeoEmo/OracleFX/commit/429ad4762b4b20c8a68495907dfdd5f04be1fc94))
* mark card art pilot as awaiting approval ([#52](https://github.com/NeoEmo/OracleFX/issues/52)) ([f02a008](https://github.com/NeoEmo/OracleFX/commit/f02a008c30667438a86333f5c482334c14ce6f45))

## [0.6.0](https://github.com/NeoEmo/OracleFX/compare/v0.5.0...v0.6.0) (2026-12-23)


### Features

* add face-down interactive card scene with position labels ([#40](https://github.com/NeoEmo/OracleFX/issues/40)) ([2e39f16](https://github.com/NeoEmo/OracleFX/commit/2e39f166f471d0bb5f004ed776f72514dfcce2f5))
* add full idempotent deck reset ([#43](https://github.com/NeoEmo/OracleFX/issues/43)) ([f811eb7](https://github.com/NeoEmo/OracleFX/commit/f811eb7be3a36701e4c47e537f3ba335af264c25))
* add hover press feedback and magic cursor ([#42](https://github.com/NeoEmo/OracleFX/issues/42)) ([cf1c980](https://github.com/NeoEmo/OracleFX/commit/cf1c980b01cdfe061f75c79584c862e5968a4535))
* add interactive spread session and oracle prompts ([#40](https://github.com/NeoEmo/OracleFX/issues/40)) ([aec65c1](https://github.com/NeoEmo/OracleFX/commit/aec65c1c8ed42ad3862d6b9761cf096dd6e99ea9))
* animate automatic deck reshuffle ([#41](https://github.com/NeoEmo/OracleFX/issues/41)) ([a7d3813](https://github.com/NeoEmo/OracleFX/commit/a7d3813cf8b79d2d5d4070a563cb861dd6797e19))
* auto-size drawn cards area without vertical scroll ([#39](https://github.com/NeoEmo/OracleFX/issues/39)) ([702e996](https://github.com/NeoEmo/OracleFX/commit/702e996426655537009fc752e823383d9134ed96))
* expose deck card counts and validate question text ([#38](https://github.com/NeoEmo/OracleFX/issues/38)) ([5578917](https://github.com/NeoEmo/OracleFX/commit/5578917dd2d1ed2802ca7c4a92f597b1e91167ba))
* localize interface and persist language selection ([#37](https://github.com/NeoEmo/OracleFX/issues/37)) ([f19a724](https://github.com/NeoEmo/OracleFX/commit/f19a7245523f2c04d1f161f6cd6f72b498ac95b2))
* show active deck counter and guard empty questions ([#38](https://github.com/NeoEmo/OracleFX/issues/38)) ([60eb9e2](https://github.com/NeoEmo/OracleFX/commit/60eb9e2daf946b7fdf6bd68dd9c88268e8e82a4d))
* skip active typing on free scene click ([#45](https://github.com/NeoEmo/OracleFX/issues/45)) ([daa407f](https://github.com/NeoEmo/OracleFX/commit/daa407f349b23d793dacd99bba4d32d1ed795ba2))
* wire interactive spread and independent typewriters ([#40](https://github.com/NeoEmo/OracleFX/issues/40)) ([b65af7c](https://github.com/NeoEmo/OracleFX/commit/b65af7c8ea7439541a04b02fc5f2d6d672329abb))
* этап 2 — интерактивный расклад, язык интерфейса и верхняя панель ([71501cc](https://github.com/NeoEmo/OracleFX/commit/71501cc2920dddd300b355fe752121712dc80330))


### Bug Fixes

* align card hit-testing with hover and press feedback ([#42](https://github.com/NeoEmo/OracleFX/issues/42)) ([9ca2b96](https://github.com/NeoEmo/OracleFX/commit/9ca2b961e677a156a6512fac4fcb508e6fa46306))
* derive jpackage version without snapshot suffix ([#36](https://github.com/NeoEmo/OracleFX/issues/36)) ([c3708e0](https://github.com/NeoEmo/OracleFX/commit/c3708e0d4c66d25a6392f70b0b23cda510e9e4b7))
* make question prompt refresh null-safe and simplify card clicks ([#36](https://github.com/NeoEmo/OracleFX/issues/36)) ([74f7408](https://github.com/NeoEmo/OracleFX/commit/74f7408d20a60cb53d836d8bba16eed8a3c5948b))
* render position labels and fit bottom panel at minimum size ([#44](https://github.com/NeoEmo/OracleFX/issues/44)) ([fa29d05](https://github.com/NeoEmo/OracleFX/commit/fa29d0507f0fd015dad70a8fb5d0d407043cf963))
* repair release-please state and prepare 0.6.0 ([a1007c3](https://github.com/NeoEmo/OracleFX/commit/a1007c33bdba5fec03f0826534ef5275229f1de8))
* repair release-please state for 0.6.0 ([#48](https://github.com/NeoEmo/OracleFX/issues/48)) ([f0152fb](https://github.com/NeoEmo/OracleFX/commit/f0152fbc6b31ec681c2b30818f663dd81af34d78))


### Documentation

* describe hard reset UI smoke checks ([#43](https://github.com/NeoEmo/OracleFX/issues/43)) ([2251c7b](https://github.com/NeoEmo/OracleFX/commit/2251c7b28cd8ef54e39fef4a0b200b59f10f37e1))
* describe hover press and cursor smoke checks ([#42](https://github.com/NeoEmo/OracleFX/issues/42)) ([7ff2fdc](https://github.com/NeoEmo/OracleFX/commit/7ff2fdc6295255458352b8edf7ec4f9d97b0a363))
* describe reshuffle UI smoke checks ([#41](https://github.com/NeoEmo/OracleFX/issues/41)) ([9b67d23](https://github.com/NeoEmo/OracleFX/commit/9b67d230969658922e0c5b07345e54c5cb7ad474))
* describe stage 2 stack, UI smoke, libraries and glossary ([#44](https://github.com/NeoEmo/OracleFX/issues/44)) ([bf555cd](https://github.com/NeoEmo/OracleFX/commit/bf555cd0cf04faeedbeeac8e4caae5bff8abd61e))
* fill stage 2 roadmap and future ideas ([#44](https://github.com/NeoEmo/OracleFX/issues/44)) ([4cf38ea](https://github.com/NeoEmo/OracleFX/commit/4cf38eaf1927507e0f4767f1b763f47d3814b12a))
* reconcile glossary with accepted stage 2 identifiers ([#44](https://github.com/NeoEmo/OracleFX/issues/44)) ([7546a6b](https://github.com/NeoEmo/OracleFX/commit/7546a6b380461223d3affaff7298d03deaf66071))
* upadte readme for OracleFX 2.0 0.5.1 ([11d5df1](https://github.com/NeoEmo/OracleFX/commit/11d5df16c0569e7f865764509e9017c69aeb8868))
* update build workflow and roadmap status ([63a8900](https://github.com/NeoEmo/OracleFX/commit/63a890037e5dfd5873c084aac149af264d763a12))
* update ROADMAP to next step ([eff46ef](https://github.com/NeoEmo/OracleFX/commit/eff46ef080f9aaf2abd944f1973f7531630d9b64))

## [0.5.0](https://github.com/NeoEmo/OracleFX/compare/v0.4.0...v0.5.0) (2026-12-22)


### Features

* add card and deck domain model ([#6](https://github.com/NeoEmo/OracleFX/issues/6)) ([ec4a6e5](https://github.com/NeoEmo/OracleFX/commit/ec4a6e5ce1db1928914ecf62a5274370d540f8c2))
* deal readings from the model deck ([#7](https://github.com/NeoEmo/OracleFX/issues/7)) ([9fc330b](https://github.com/NeoEmo/OracleFX/commit/9fc330b5b6dab44c3c00762d4c97d7b1b76e00c9))


### Bug Fixes

* avoid debug stack trace in UI smoke ([#23](https://github.com/NeoEmo/OracleFX/issues/23)) ([62c202d](https://github.com/NeoEmo/OracleFX/commit/62c202d6f3598b94aa8fef12d660220b1378e513))
* avoid duplicate cards when spreads cross exhaustion ([#7](https://github.com/NeoEmo/OracleFX/issues/7)) ([faa8de3](https://github.com/NeoEmo/OracleFX/commit/faa8de33ae7d3bfaea860bd3ceffa0624e3e740e))
* avoid integer arithmetic in newly split drawing code ([#23](https://github.com/NeoEmo/OracleFX/issues/23)) ([6ccfba8](https://github.com/NeoEmo/OracleFX/commit/6ccfba840ec343b566c67b8bd753b69bb6c5954c))
* declare sonar-maven-plugin so sonar:sonar resolves ([#12](https://github.com/NeoEmo/OracleFX/issues/12)) ([d6f3466](https://github.com/NeoEmo/OracleFX/commit/d6f3466ca80e55b4cb1d11c724ae888cde450805))
* load oracle text from catalog with safe fallback ([#18](https://github.com/NeoEmo/OracleFX/issues/18)) ([0537b7f](https://github.com/NeoEmo/OracleFX/commit/0537b7fa8f96185ac04a5452fe2d3b6c7111287a))
* map prediction modes correctly and restore oracle fallback ([#17](https://github.com/NeoEmo/OracleFX/issues/17), [#18](https://github.com/NeoEmo/OracleFX/issues/18)) ([b9c83a8](https://github.com/NeoEmo/OracleFX/commit/b9c83a834210423f03ba57d1c2049fa8225e3a40))
* resolve Sonar reliability bug findings ([#12](https://github.com/NeoEmo/OracleFX/issues/12)) ([6083c16](https://github.com/NeoEmo/OracleFX/commit/6083c16ed262412c8da057728c8c83ed70ea29a6))
* restore oracle speech animation and align UI with glossary ([#9](https://github.com/NeoEmo/OracleFX/issues/9)) ([fe61a60](https://github.com/NeoEmo/OracleFX/commit/fe61a60896edd2b75cc8efa9f228e0d8205e6334))
* restore public TarotCatalog factory ([#23](https://github.com/NeoEmo/OracleFX/issues/23)) ([eb86dc8](https://github.com/NeoEmo/OracleFX/commit/eb86dc865b872ebb6d2712745a42c447ba640730))


### Documentation

* add glossary, ADRs and stack notes ([#3](https://github.com/NeoEmo/OracleFX/issues/3)) ([0771cc6](https://github.com/NeoEmo/OracleFX/commit/0771cc674dd55b6a32e3cc5807da88e45c138d51))
* add mental programming ADR ([#23](https://github.com/NeoEmo/OracleFX/issues/23)) ([f51e7da](https://github.com/NeoEmo/OracleFX/commit/f51e7daf5e3dbe0d0332c2cdd684c98fa17e6016))
* add short ROADMAP.md ([899e40e](https://github.com/NeoEmo/OracleFX/commit/899e40e46034ddb3fb4467be79d9ce4f03eff131))
* add trailing newline to AGENTS.md ([62b40b1](https://github.com/NeoEmo/OracleFX/commit/62b40b18566fb39e9abfcde7d56eb22a41c66149))
* add UI smoke checklist and update roadmap ([#23](https://github.com/NeoEmo/OracleFX/issues/23)) ([65eefbb](https://github.com/NeoEmo/OracleFX/commit/65eefbb3c3a040ce73316ff8136dca1b33efca8f))
* document release and dependency automation ([acd2e70](https://github.com/NeoEmo/OracleFX/commit/acd2e7095bd490307745be1cd509f9b4091d32ca))
* refresh project documentation after stage 1 ([#23](https://github.com/NeoEmo/OracleFX/issues/23)) ([6dbef61](https://github.com/NeoEmo/OracleFX/commit/6dbef61a958679834b07641f181d4c26863f7e12))
* split stack and libraries documentation ([#23](https://github.com/NeoEmo/OracleFX/issues/23)) ([92eb980](https://github.com/NeoEmo/OracleFX/commit/92eb9807a676f11d76da06e65ac5dd1d84a656a7))
