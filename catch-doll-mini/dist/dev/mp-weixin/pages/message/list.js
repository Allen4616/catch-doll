"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const pageSize = 10;
const loginEmptyTitle = "登录后查看消息";
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const page = common_vendor.ref(1);
    const total = common_vendor.ref(0);
    const unreadCount = common_vendor.ref(0);
    const loading = common_vendor.ref(false);
    const finished = common_vendor.ref(false);
    const errorMessage = common_vendor.ref("");
    const messages = common_vendor.ref([]);
    const currentFilter = common_vendor.ref("all");
    const typeMeta = {
      1: { name: "系统通知", short: "系", className: "system" },
      2: { name: "订单通知", short: "单", className: "order" },
      3: { name: "售后通知", short: "售", className: "refund" },
      4: { name: "活动通知", short: "活", className: "activity" }
    };
    const filters = [
      { key: "all", label: "全部", title: "全部消息" },
      { key: "unread", label: "未读", title: "未读消息", isRead: 0 },
      { key: "read", label: "已读", title: "已读消息", isRead: 1 },
      { key: "system", label: "系统", title: "系统通知", messageType: 1 },
      { key: "order", label: "订单", title: "订单通知", messageType: 2 },
      { key: "refund", label: "售后", title: "售后通知", messageType: 3 },
      { key: "activity", label: "活动", title: "活动通知", messageType: 4 }
    ];
    const currentFilterMeta = common_vendor.computed(() => filters.find((item) => item.key === currentFilter.value) || filters[0]);
    const emptyState = common_vendor.computed(() => {
      const titleMap = {
        all: "暂无消息",
        unread: "暂无未读消息",
        read: "暂无已读消息",
        system: "暂无系统通知",
        order: "暂无订单通知",
        refund: "暂无售后通知",
        activity: "暂无活动通知"
      };
      return {
        title: titleMap[currentFilter.value] || "暂无消息",
        desc: currentFilter.value === "all" ? "订单、支付和售后进展会显示在这里" : "当前筛选下还没有新通知",
        action: currentFilter.value === "all" ? "去首页" : "查看全部"
      };
    });
    function normalizeMessage(raw = {}) {
      const type = typeMeta[Number(raw.messageType)] || typeMeta[1];
      const isRead = raw.isRead === true || raw.isRead === 1 || raw.isRead === "1";
      return {
        ...raw,
        id: raw.id,
        title: raw.title || "未知消息",
        content: raw.content || raw.summary || "暂无内容",
        isRead,
        messageType: Number(raw.messageType || 1),
        typeName: type.name,
        typeShort: type.short,
        typeClass: type.className,
        linkType: Number(raw.linkType || 0),
        linkId: raw.linkId,
        createTimeText: formatTime(raw.createTime)
      };
    }
    function normalizeList(data) {
      const records = Array.isArray(data) ? data : (data == null ? void 0 : data.records) || (data == null ? void 0 : data.list) || [];
      total.value = Number((data == null ? void 0 : data.total) ?? (data == null ? void 0 : data.totalCount) ?? records.length);
      return records.map(normalizeMessage);
    }
    function buildQuery() {
      const meta = currentFilterMeta.value;
      const query = { page: page.value, size: pageSize };
      if (meta.messageType) query.messageType = meta.messageType;
      if (meta.isRead !== void 0) query.isRead = meta.isRead;
      return query;
    }
    async function loadUnreadCount() {
      try {
        const data = await utils_api.api.messageList({ page: 1, size: 1, isRead: 0 });
        const records = (data == null ? void 0 : data.records) || (data == null ? void 0 : data.list) || [];
        unreadCount.value = Number((data == null ? void 0 : data.total) ?? (data == null ? void 0 : data.totalCount) ?? records.length ?? 0);
      } catch (error) {
        unreadCount.value = 0;
      }
    }
    async function loadMessages(reset = false) {
      if (!utils_api.requireLogin()) {
        errorMessage.value = loginEmptyTitle;
        return;
      }
      if (loading.value || finished.value && !reset) return;
      if (reset) {
        page.value = 1;
        finished.value = false;
        errorMessage.value = "";
      }
      loading.value = true;
      try {
        const data = await utils_api.api.messageList(buildQuery());
        const nextRecords = normalizeList(data);
        messages.value = page.value === 1 ? nextRecords : messages.value.concat(nextRecords);
        const loaded = messages.value.length;
        finished.value = nextRecords.length < pageSize || total.value > 0 && loaded >= total.value;
        page.value += 1;
        errorMessage.value = "";
        await loadUnreadCount();
      } catch (error) {
        errorMessage.value = (error == null ? void 0 : error.message) || "消息加载失败，请检查网络后重试";
      } finally {
        loading.value = false;
        common_vendor.index.stopPullDownRefresh();
      }
    }
    function reload() {
      loadMessages(true);
    }
    function switchFilter(key) {
      if (currentFilter.value === key) return;
      currentFilter.value = key;
      loadMessages(true);
    }
    async function handleRead(item) {
      await utils_api.api.markMessageRead(item.id);
      item.isRead = true;
      await loadUnreadCount();
    }
    async function openMessageActions(item) {
      const itemList = item.isRead ? ["删除消息"] : ["标记已读", "删除消息"];
      try {
        const result = await common_vendor.index.showActionSheet({ itemList });
        const selected = itemList[result.tapIndex];
        if (selected === "标记已读") {
          await handleRead(item);
          return;
        }
        if (selected === "删除消息") {
          await handleDelete(item);
        }
      } catch (error) {
      }
    }
    async function handleReadAll() {
      if (unreadCount.value === 0) return;
      const result = await common_vendor.index.showModal({
        title: "全部已读",
        content: "确认将所有未读消息全部标记为已读？",
        confirmText: "确认"
      });
      if (!result.confirm) return;
      await utils_api.api.markAllMessagesRead();
      common_vendor.index.showToast({ title: "已全部标记为已读", icon: "success" });
      loadMessages(true);
    }
    async function handleDelete(item) {
      const result = await common_vendor.index.showModal({
        title: "删除消息",
        content: "删除后该消息将不再显示，确认删除？",
        confirmText: "删除"
      });
      if (!result.confirm) return;
      await utils_api.api.deleteMessage(item.id);
      messages.value = messages.value.filter((message) => message.id !== item.id);
      if (!item.isRead) await loadUnreadCount();
    }
    function goDetail(item) {
      common_vendor.index.navigateTo({ url: `/pages/message/detail?id=${item.id}` });
    }
    function handleEmptyAction() {
      if (currentFilter.value === "all") {
        common_vendor.index.switchTab({ url: "/pages/index/index" });
        return;
      }
      switchFilter("all");
    }
    function formatTime(value) {
      if (!value) return "时间待同步";
      const normalized = String(value).replace("T", " ");
      return normalized.length > 16 ? normalized.slice(0, 16) : normalized;
    }
    common_vendor.onLoad((options) => {
      if (options.messageType) {
        const matched = filters.find((item) => String(item.messageType) === String(options.messageType));
        if (matched) currentFilter.value = matched.key;
      }
    });
    common_vendor.onShow(() => loadMessages(true));
    common_vendor.onPullDownRefresh(() => loadMessages(true));
    common_vendor.onReachBottom(() => loadMessages());
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(filters, (item, k0, i0) => {
          return {
            a: common_vendor.t(item.label),
            b: item.key,
            c: currentFilter.value === item.key ? 1 : "",
            d: common_vendor.o(($event) => switchFilter(item.key), item.key)
          };
        }),
        b: common_vendor.t(currentFilterMeta.value.title),
        c: common_vendor.t(unreadCount.value > 0 ? `未读 ${unreadCount.value} 条` : "暂无未读"),
        d: unreadCount.value === 0 ? 1 : "",
        e: common_vendor.o(handleReadAll, "84"),
        f: loading.value && !messages.value.length
      }, loading.value && !messages.value.length ? {
        g: common_vendor.f(4, (item, k0, i0) => {
          return {
            a: item
          };
        })
      } : errorMessage.value && !messages.value.length ? {
        i: common_vendor.t(errorMessage.value),
        j: common_vendor.o(reload, "f6")
      } : messages.value.length ? common_vendor.e({
        l: common_vendor.f(messages.value, (item, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(item.typeShort),
            b: common_vendor.n(item.typeClass),
            c: common_vendor.t(item.title),
            d: !item.isRead
          }, !item.isRead ? {} : {}, {
            e: common_vendor.o(($event) => openMessageActions(item), item.id),
            f: common_vendor.t(item.content),
            g: common_vendor.t(item.typeName),
            h: common_vendor.t(item.createTimeText),
            i: common_vendor.o(($event) => goDetail(item), item.id),
            j: item.id,
            k: !item.isRead ? 1 : "",
            l: common_vendor.o(($event) => goDetail(item), item.id)
          });
        }),
        m: errorMessage.value
      }, errorMessage.value ? {
        n: common_vendor.o(loadMessages, "5c")
      } : finished.value ? {} : loading.value ? {} : {}, {
        o: finished.value,
        p: loading.value
      }) : {
        q: common_vendor.t(emptyState.value.title),
        r: common_vendor.t(emptyState.value.desc),
        s: common_vendor.t(emptyState.value.action),
        t: common_vendor.o(handleEmptyAction, "ea")
      }, {
        h: errorMessage.value && !messages.value.length,
        k: messages.value.length
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-b0aea56a"]]);
wx.createPage(MiniProgramPage);
