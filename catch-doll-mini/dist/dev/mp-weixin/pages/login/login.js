"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "login",
  setup(__props) {
    const form = common_vendor.reactive({ username: "", password: "" });
    const submit = async () => {
      const data = await utils_api.api.login(form);
      common_vendor.index.setStorageSync("token", data.token);
      common_vendor.index.setStorageSync("userInfo", data.user || data);
      common_vendor.index.showToast({ title: "登录成功", icon: "success" });
      setTimeout(() => common_vendor.index.navigateBack(), 300);
    };
    return (_ctx, _cache) => {
      return {
        a: form.username,
        b: common_vendor.o(($event) => form.username = $event.detail.value, "b0"),
        c: form.password,
        d: common_vendor.o(($event) => form.password = $event.detail.value, "33"),
        e: common_vendor.o(submit, "4a")
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-cdfe2409"]]);
wx.createPage(MiniProgramPage);
