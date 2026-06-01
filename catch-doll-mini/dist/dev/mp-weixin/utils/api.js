"use strict";
const common_vendor = require("../common/vendor.js");
const API_BASE_URL_KEY = "apiBaseUrl";
const DEFAULT_BASE_URL = "http://127.0.0.1:8080/api";
const getBaseUrl = () => (common_vendor.index.getStorageSync(API_BASE_URL_KEY) || DEFAULT_BASE_URL).replace(/\/+$/, "");
const getToken = () => common_vendor.index.getStorageSync("token") || "";
const isLoggedIn = () => !!getToken();
function requireLogin() {
  if (isLoggedIn()) return true;
  common_vendor.index.showToast({ title: "请先登录", icon: "none" });
  setTimeout(() => common_vendor.index.navigateTo({ url: "/pages/login/login" }), 250);
  return false;
}
function request(options) {
  return new Promise((resolve, reject) => {
    const baseUrl = getBaseUrl();
    if (!baseUrl) {
      const error = new Error("未配置接口地址");
      common_vendor.index.showToast({ title: "请先配置接口地址", icon: "none" });
      reject(error);
      return;
    }
    common_vendor.index.request({
      url: baseUrl + options.url,
      method: options.method || "GET",
      data: options.data || {},
      timeout: options.timeout || 1e4,
      header: {
        "Content-Type": "application/json",
        Authorization: getToken() ? `Bearer ${getToken()}` : ""
      },
      success: (res) => {
        const data = res.data || {};
        if (data.code === 200) {
          resolve(data.data);
          return;
        }
        if (data.code === 401) {
          common_vendor.index.removeStorageSync("token");
          common_vendor.index.removeStorageSync("userInfo");
        }
        common_vendor.index.showToast({ title: data.message || "请求失败", icon: "none" });
        reject(data);
      },
      fail: (err) => {
        common_vendor.index.showToast({ title: "网络异常", icon: "none" });
        reject(err);
      }
    });
  });
}
const api = {
  login: (data) => request({ url: "/user/login", method: "POST", data }),
  homeModules: () => request({ url: "/home/module/active" }),
  goodsList: (data) => request({ url: "/goods/list", data }),
  goodsDetail: (id) => request({ url: "/goods/detail", data: { id } }),
  categoryTree: () => request({ url: "/category/tree" }),
  cartList: () => request({ url: "/cart/list" }),
  addCart: (data) => request({ url: "/cart/add", method: "POST", data }),
  updateCart: (data) => request({ url: "/cart/update", method: "PUT", data }),
  deleteCart: (id) => request({ url: "/cart/delete", method: "DELETE", data: { id } }),
  addressList: () => request({ url: "/address/list" }),
  addAddress: (data) => request({ url: "/address/add", method: "POST", data }),
  updateAddress: (data) => request({ url: "/address/update", method: "PUT", data }),
  deleteAddress: (id) => request({ url: `/address/delete?id=${id}`, method: "DELETE" }),
  createOrder: (data) => request({ url: "/order/create", method: "POST", data, timeout: 12e3 }),
  orderList: (data) => request({ url: "/order/list", data }),
  orderDetail: (id) => request({ url: "/order/detail", data: { id } }),
  orderLog: (orderId) => request({ url: `/order/log/${orderId}` }),
  messageList: (data) => request({ url: "/message/list", data }),
  messageDetail: (id) => request({ url: `/message/detail/${id}` }),
  markMessageRead: (id) => request({ url: `/message/read/${id}`, method: "POST" }),
  markAllMessagesRead: () => request({ url: "/message/readAll", method: "POST" }),
  deleteMessage: (id) => request({ url: `/message/delete/${id}`, method: "DELETE" }),
  payOrder: (orderId) => request({ url: "/pay/wechat/create", method: "POST", data: { orderId } }),
  mockPaySuccess: (data) => request({ url: "/pay/mock/success", method: "POST", data }),
  getAvailableCoupons: (orderAmount) => request({ url: "/coupon/available", data: { orderAmount } }),
  confirmOrder: (id) => request({ url: `/order/confirm?id=${id}`, method: "PUT" }),
  submitPublicTransfer: (data) => request({ url: "/order/public-transfer/submit", method: "POST", data }),
  applyRefund: (data) => request({ url: "/refund/apply", method: "POST", data }),
  uploadImage: (filePath) => uploadFile(filePath, "/file/upload/image")
};
function resolveAssetUrl(url) {
  if (!url) return "";
  if (/^https?:\/\//i.test(url) || url.startsWith("/static/")) return url.replace("://localhost", "://127.0.0.1");
  const origin = getBaseUrl().replace(/\/api$/, "");
  if (!origin) return url;
  return url.startsWith("/") ? origin + url : `${origin}/${url}`;
}
function uploadFile(filePath, url) {
  return new Promise((resolve, reject) => {
    const baseUrl = getBaseUrl();
    if (!baseUrl) {
      reject(new Error("未配置接口地址"));
      return;
    }
    common_vendor.index.uploadFile({
      url: baseUrl + url,
      filePath,
      name: "file",
      header: {
        Authorization: getToken() ? `Bearer ${getToken()}` : ""
      },
      success: (res) => {
        const data = JSON.parse(res.data || "{}");
        if (data.code === 200) {
          resolve(data.data);
        } else {
          reject(data);
        }
      },
      fail: reject
    });
  });
}
exports.api = api;
exports.requireLogin = requireLogin;
exports.resolveAssetUrl = resolveAssetUrl;
