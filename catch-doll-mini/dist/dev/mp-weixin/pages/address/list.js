"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const addresses = common_vendor.ref([]);
    const selectMode = common_vendor.ref(false);
    const editMode = common_vendor.ref(false);
    const loading = common_vendor.ref(false);
    const saving = common_vendor.ref(false);
    const selectedAddressId = common_vendor.ref(null);
    const editingAddressId = common_vendor.ref(null);
    const form = common_vendor.reactive({
      receiverName: "",
      receiverPhone: "",
      province: "",
      city: "",
      district: "",
      detailAddress: "",
      isDefault: 0
    });
    const formErrors = common_vendor.reactive({});
    const normalizeList = (data) => Array.isArray(data) ? data : (data == null ? void 0 : data.list) || (data == null ? void 0 : data.records) || [];
    const normalizeDefaultAddress = (list) => {
      let defaultFound = false;
      return list.map((item, index) => {
        const isDefault = item.isDefault === 1 || !defaultFound && index === 0 && !list.some((address) => address.isDefault === 1);
        if (isDefault) defaultFound = true;
        return { ...item, isDefault: isDefault ? 1 : 0 };
      });
    };
    const resetForm = () => {
      Object.assign(form, {
        receiverName: "",
        receiverPhone: "",
        province: "",
        city: "",
        district: "",
        detailAddress: "",
        isDefault: addresses.value.length ? 0 : 1
      });
      Object.keys(formErrors).forEach((key) => delete formErrors[key]);
    };
    const formatAddress = (item) => `${item.province || ""}${item.city || ""}${item.district || ""}${item.detailAddress || ""}`;
    const refreshSelectedAddress = () => {
      const selected = common_vendor.index.getStorageSync("checkoutAddress");
      selectedAddressId.value = (selected == null ? void 0 : selected.id) || null;
    };
    const loadData = async () => {
      if (!utils_api.requireLogin()) return;
      loading.value = true;
      try {
        const list = normalizeList(await utils_api.api.addressList());
        addresses.value = normalizeDefaultAddress(list);
        refreshSelectedAddress();
      } finally {
        loading.value = false;
      }
    };
    const validateForm = () => {
      Object.keys(formErrors).forEach((key) => delete formErrors[key]);
      if (!form.receiverName) formErrors.receiverName = "请填写收货人姓名";
      if (!form.receiverPhone) {
        formErrors.receiverPhone = "请填写手机号";
      } else if (!/^1\d{10}$/.test(form.receiverPhone)) {
        formErrors.receiverPhone = "请输入 11 位手机号";
      }
      if (!form.province) formErrors.province = "请填写省份";
      if (!form.city) formErrors.city = "请填写城市";
      if (!form.district) formErrors.district = "请填写区县";
      if (!form.detailAddress) formErrors.detailAddress = "请填写详细地址";
      const firstError = Object.values(formErrors)[0];
      if (firstError) {
        common_vendor.index.showToast({ title: firstError, icon: "none" });
        return false;
      }
      return true;
    };
    const startAddAddress = () => {
      editingAddressId.value = null;
      resetForm();
      editMode.value = true;
    };
    const editAddress = (item) => {
      editingAddressId.value = item.id;
      Object.assign(form, {
        receiverName: item.receiverName || "",
        receiverPhone: item.receiverPhone || "",
        province: item.province || "",
        city: item.city || "",
        district: item.district || "",
        detailAddress: item.detailAddress || "",
        isDefault: item.isDefault === 1 ? 1 : 0
      });
      Object.keys(formErrors).forEach((key) => delete formErrors[key]);
      editMode.value = true;
    };
    const cancelEdit = () => {
      editMode.value = false;
      editingAddressId.value = null;
      resetForm();
    };
    const toggleDefault = (event) => {
      form.isDefault = event.detail.value ? 1 : 0;
    };
    const safeBackToCheckout = () => {
      const pages = getCurrentPages();
      if (pages.length > 1) {
        common_vendor.index.navigateBack();
        return;
      }
      common_vendor.index.redirectTo({ url: "/pages/order/confirm" });
    };
    const selectAddress = (item) => {
      if (!selectMode.value) return;
      common_vendor.index.setStorageSync("checkoutAddress", item);
      selectedAddressId.value = item.id;
      safeBackToCheckout();
    };
    const saveAndUseAddress = (savedAddress) => {
      const matched = addresses.value.find((item) => item.id === (savedAddress == null ? void 0 : savedAddress.id)) || addresses.value.find((item) => item.receiverPhone === form.receiverPhone && item.detailAddress === form.detailAddress) || savedAddress;
      if (matched == null ? void 0 : matched.id) {
        selectAddress(matched);
      }
    };
    const save = async () => {
      if (saving.value || !validateForm()) return;
      saving.value = true;
      try {
        const payload = { ...form, isDefault: form.isDefault === 1 || !addresses.value.length ? 1 : 0 };
        let savedAddress = null;
        if (editingAddressId.value) {
          savedAddress = { ...payload, id: editingAddressId.value };
          await utils_api.api.updateAddress(savedAddress);
        } else {
          const result = await utils_api.api.addAddress(payload);
          savedAddress = (result == null ? void 0 : result.id) ? result : payload;
        }
        common_vendor.index.showToast({ title: "地址已保存", icon: "success" });
        await loadData();
        if (payload.isDefault === 1) {
          addresses.value = addresses.value.map((item) => ({ ...item, isDefault: item.id === (savedAddress == null ? void 0 : savedAddress.id) ? 1 : 0 }));
        }
        const checkoutAddress = common_vendor.index.getStorageSync("checkoutAddress");
        if (editingAddressId.value && (checkoutAddress == null ? void 0 : checkoutAddress.id) === editingAddressId.value) {
          const updated = addresses.value.find((item) => item.id === editingAddressId.value) || savedAddress;
          common_vendor.index.setStorageSync("checkoutAddress", updated);
        }
        if (selectMode.value && !editingAddressId.value) {
          saveAndUseAddress(savedAddress);
          return;
        }
        editMode.value = false;
        editingAddressId.value = null;
        resetForm();
      } catch (err) {
        common_vendor.index.showToast({ title: (err == null ? void 0 : err.message) || "地址保存失败，请重试", icon: "none" });
      } finally {
        saving.value = false;
      }
    };
    const setDefaultAddress = async (item) => {
      await utils_api.api.updateAddress({ ...item, isDefault: 1 });
      addresses.value = addresses.value.map((address) => ({ ...address, isDefault: address.id === item.id ? 1 : 0 }));
      common_vendor.index.showToast({ title: "已设为默认", icon: "success" });
      loadData();
    };
    const clearDeletedCheckoutAddress = (deletedId) => {
      const selected = common_vendor.index.getStorageSync("checkoutAddress");
      if ((selected == null ? void 0 : selected.id) === deletedId) {
        common_vendor.index.removeStorageSync("checkoutAddress");
        selectedAddressId.value = null;
      }
    };
    const ensureDefaultAfterDelete = async () => {
      if (!addresses.value.length || addresses.value.some((item) => item.isDefault === 1)) return;
      const nextDefault = addresses.value[0];
      await utils_api.api.updateAddress({ ...nextDefault, isDefault: 1 });
      addresses.value = addresses.value.map((item) => ({ ...item, isDefault: item.id === nextDefault.id ? 1 : 0 }));
    };
    const deleteAddress = (item) => {
      const content = item.isDefault === 1 ? "删除后将使用其他地址作为默认地址，确认删除吗？" : "确认删除该收货地址吗？";
      common_vendor.index.showModal({
        title: "删除地址",
        content,
        confirmText: "删除",
        confirmColor: "#F04438",
        success: async (res) => {
          if (!res.confirm) return;
          try {
            await utils_api.api.deleteAddress(item.id);
            clearDeletedCheckoutAddress(item.id);
            addresses.value = addresses.value.filter((address) => address.id !== item.id);
            await ensureDefaultAfterDelete();
            common_vendor.index.showToast({ title: "地址已删除", icon: "success" });
            loadData();
          } catch (err) {
            common_vendor.index.showToast({ title: (err == null ? void 0 : err.message) || "删除失败，请重试", icon: "none" });
          }
        }
      });
    };
    common_vendor.onLoad((options) => {
      selectMode.value = (options == null ? void 0 : options.select) === "1" || (options == null ? void 0 : options.from) === "checkout";
      refreshSelectedAddress();
    });
    common_vendor.onShow(() => {
      editMode.value = false;
      loadData();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: !editMode.value
      }, !editMode.value ? common_vendor.e({
        b: common_vendor.t(selectMode.value ? "请选择收货地址，选择后返回确认订单页" : "管理常用收货地址"),
        c: selectMode.value ? 1 : "",
        d: loading.value
      }, loading.value ? {} : addresses.value.length ? {
        f: common_vendor.f(addresses.value, (item, k0, i0) => {
          return common_vendor.e(selectMode.value ? {
            a: selectedAddressId.value === item.id ? 1 : ""
          } : {}, {
            b: common_vendor.t(item.receiverName),
            c: common_vendor.t(item.receiverPhone),
            d: item.isDefault === 1
          }, item.isDefault === 1 ? {} : {}, {
            e: common_vendor.t(formatAddress(item)),
            f: common_vendor.o(($event) => selectAddress(item), item.id),
            g: common_vendor.o(($event) => editAddress(item), item.id),
            h: item.isDefault !== 1
          }, item.isDefault !== 1 ? {
            i: common_vendor.o(($event) => setDefaultAddress(item), item.id)
          } : {}, {
            j: common_vendor.o(($event) => deleteAddress(item), item.id),
            k: item.id,
            l: selectMode.value && selectedAddressId.value === item.id ? 1 : ""
          });
        }),
        g: selectMode.value
      } : {
        h: common_vendor.t(selectMode.value ? "请先新增地址，保存后用于本次订单" : "新增地址后，结算时可直接选择使用"),
        i: common_vendor.o(startAddAddress, "b7")
      }, {
        e: addresses.value.length
      }) : common_vendor.e({
        j: common_vendor.t(editingAddressId.value ? "编辑收货地址" : "新增收货地址"),
        k: formErrors.receiverName ? 1 : "",
        l: form.receiverName,
        m: common_vendor.o(common_vendor.m(($event) => form.receiverName = $event.detail.value, {
          trim: true
        }), "e8"),
        n: formErrors.receiverName
      }, formErrors.receiverName ? {
        o: common_vendor.t(formErrors.receiverName)
      } : {}, {
        p: formErrors.receiverPhone ? 1 : "",
        q: form.receiverPhone,
        r: common_vendor.o(common_vendor.m(($event) => form.receiverPhone = $event.detail.value, {
          trim: true
        }), "ab"),
        s: formErrors.receiverPhone
      }, formErrors.receiverPhone ? {
        t: common_vendor.t(formErrors.receiverPhone)
      } : {}, {
        v: formErrors.province ? 1 : "",
        w: form.province,
        x: common_vendor.o(common_vendor.m(($event) => form.province = $event.detail.value, {
          trim: true
        }), "26"),
        y: formErrors.province
      }, formErrors.province ? {
        z: common_vendor.t(formErrors.province)
      } : {}, {
        A: formErrors.city ? 1 : "",
        B: form.city,
        C: common_vendor.o(common_vendor.m(($event) => form.city = $event.detail.value, {
          trim: true
        }), "54"),
        D: formErrors.city
      }, formErrors.city ? {
        E: common_vendor.t(formErrors.city)
      } : {}, {
        F: formErrors.district ? 1 : "",
        G: form.district,
        H: common_vendor.o(common_vendor.m(($event) => form.district = $event.detail.value, {
          trim: true
        }), "31"),
        I: formErrors.district
      }, formErrors.district ? {
        J: common_vendor.t(formErrors.district)
      } : {}, {
        K: formErrors.detailAddress ? 1 : "",
        L: form.detailAddress,
        M: common_vendor.o(common_vendor.m(($event) => form.detailAddress = $event.detail.value, {
          trim: true
        }), "4f"),
        N: formErrors.detailAddress
      }, formErrors.detailAddress ? {
        O: common_vendor.t(formErrors.detailAddress)
      } : {}, {
        P: form.isDefault === 1,
        Q: common_vendor.o(toggleDefault, "70"),
        R: common_vendor.o(cancelEdit, "9e"),
        S: common_vendor.t(selectMode.value && !editingAddressId.value ? "保存并使用" : "保存地址"),
        T: saving.value ? 1 : "",
        U: common_vendor.o(save, "b3")
      }), {
        V: !editMode.value && !loading.value
      }, !editMode.value && !loading.value ? {
        W: common_vendor.o(startAddAddress, "9b")
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-b9746c2a"]]);
wx.createPage(MiniProgramPage);
