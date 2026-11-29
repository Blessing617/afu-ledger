# 任务

## 1. Bug：记账面板类型残留
- [x] 1.1 修复 `RecordViewModel.reset()`：新开面板时按默认类型（支出）从 `allCategories` 重新过滤分类，不沿用上一次的过滤结果 — 验证：单测覆盖「切收入→reset→分类为支出分类且类型为 EXPENSE」
- [x] 1.2 为 reset 补 ViewModel 级单测（类型、分类、金额、账户、备注、日期全部回到新笔默认值） — 验证：`./gradlew :app:testDebugUnitTest` 通过

## 2. 功能：明细页账户筛选
- [x] 2.1 `HistoryUiState` 增加 `selectedAccountId` 与 `accounts`；`HomeViewModel` 的 `DateFilter` 增加账户维度并在 `buildState` 里对列表做账户过滤（转账按两端归属） — 验证：单测覆盖筛选与叠加日期筛选
- [x] 2.2 `HistoryScreen` 在日历下方加账户横向选择条与「只看 <账户>」胶囊，点选/再点取消 — 验证：真机截图确认条与胶囊显示、筛选生效
- [x] 2.3 确认月度汇总卡与月历不受账户筛选影响 — 验证：真机操作，筛选后汇总数字与筛选前一致

## 3. 验证与收尾
- [x] 3.1 全量单测 + release 构建通过 — 验证：`./gradlew :app:testDebugUnitTest :app:assembleRelease` 成功
- [x] 3.2 真机回归：bug 场景（收入→退出→再开）与账户筛选场景逐条走查，不删改手机既有数据 — 验证：adb 操作 + 截图留档后删除
- [ ] 3.3 版本号升级、提交、API 推送 GitHub、发 Release、adb 覆盖安装 — 验证：GitHub 上可见新 tag/Release，`dumpsys package` 显示新版本