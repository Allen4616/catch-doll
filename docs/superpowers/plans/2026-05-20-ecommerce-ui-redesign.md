# Ecommerce UI Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Apply the approved warm orange ecommerce UI style to the admin console and WeChat mini-program without changing business logic.

**Architecture:** Keep existing Vue, Element Plus, WXML, and WXSS structure. Add shared visual tokens in `App.vue` and `app.wxss`, then update key pages with ecommerce-oriented hierarchy, status colors, cards, and action emphasis.

**Tech Stack:** Vue 3, Element Plus, WeChat Mini Program WXML/WXSS.

---

### Task 1: Admin Global Theme And Shell

**Files:**
- Modify: `catch-doll-admin/src/App.vue`
- Modify: `catch-doll-admin/src/views/login/index.vue`
- Modify: `catch-doll-admin/src/views/layout/index.vue`
- Test: `catch-doll-admin` build and browser preview

- [ ] Add global CSS variables and Element Plus overrides.
- [ ] Restyle login page as ecommerce operations entry.
- [ ] Restyle layout sidebar, header, and content background.
- [ ] Verify login, route rendering, and menu permissions remain unchanged.

### Task 2: Admin Ecommerce Workbench Pages

**Files:**
- Modify: `catch-doll-admin/src/views/dashboard/index.vue`
- Modify: `catch-doll-admin/src/views/goods/index.vue`
- Modify: `catch-doll-admin/src/views/order/index.vue`
- Modify: `catch-doll-admin/src/views/public-transfer/index.vue`
- Test: `catch-doll-admin` build and browser preview

- [ ] Upgrade dashboard metrics and task cards.
- [ ] Card-style filters and ecommerce product table treatment.
- [ ] Add order status quick filters and clearer order state presentation.
- [ ] Make public-transfer page read like a receivables review desk.

### Task 3: Merchant Operations Pages

**Files:**
- Modify: `catch-doll-admin/src/views/merchant/dashboard.vue`
- Modify: `catch-doll-admin/src/views/merchant/orders.vue`
- Modify: `catch-doll-admin/src/views/merchant/account.vue`
- Test: `catch-doll-admin` build and browser preview

- [ ] Highlight merchant metrics and pending actions.
- [ ] Make shipment action obvious on merchant order list.
- [ ] Convert account overview into ecommerce finance cards.

### Task 4: WeChat Mini Program Ecommerce Theme

**Files:**
- Create or modify: `catch-doll-weixin/app.wxss`
- Modify: `catch-doll-weixin/app.json`
- Modify: `catch-doll-weixin/pages/index/index.wxml`
- Modify: `catch-doll-weixin/pages/index/index.wxss`
- Modify: `catch-doll-weixin/pages/goods/detail.wxml`
- Modify: `catch-doll-weixin/pages/goods/detail.wxss`
- Modify: `catch-doll-weixin/pages/cart/cart.wxml`
- Modify: `catch-doll-weixin/pages/cart/cart.wxss`
- Modify: `catch-doll-weixin/pages/order/list.wxml`
- Modify: `catch-doll-weixin/pages/order/list.wxss`
- Modify: `catch-doll-weixin/pages/user/user.wxml`
- Modify: `catch-doll-weixin/pages/user/user.wxss`
- Test: WeChat preview or available mini build

- [ ] Add global mini-program ecommerce classes.
- [ ] Restyle home goods feed, detail purchase bar, cart settlement, orders, and profile.
- [ ] Preserve all existing event handlers and data bindings.

### Task 5: Verification

**Files:**
- No planned source modifications.

- [ ] Run `npm run build` in `catch-doll-admin`.
- [ ] Run the available mini-program build if configured.
- [ ] Open admin dev server and capture screenshots for login/dashboard.
- [ ] Report any blocked verification with exact command output.
