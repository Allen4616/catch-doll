"use strict";
Object.defineProperty(exports, Symbol.toStringTag, { value: "Module" });
const common_vendor = require("./common/vendor.js");
if (!Math) {
  "./pages/index/index.js";
  "./pages/category/category.js";
  "./pages/goods/detail.js";
  "./pages/cart/cart.js";
  "./pages/order/confirm.js";
  "./pages/order/list.js";
  "./pages/order/detail.js";
  "./pages/login/login.js";
  "./pages/address/list.js";
  "./pages/refund/apply.js";
  "./pages/message/list.js";
  "./pages/message/detail.js";
  "./pages/mine/mine.js";
}
const _sfc_main = {};
function _sfc_render(_ctx, _cache) {
  return {};
}
const App = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["render", _sfc_render]]);
function createApp() {
  const app = common_vendor.createSSRApp(App);
  return { app };
}
createApp().app.mount("#app");
exports.createApp = createApp;
