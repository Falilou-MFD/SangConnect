import '@vaadin/polymer-legacy-adapter/style-modules.js';
import '@vaadin/login/src/vaadin-login-overlay.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/comboBoxConnector.js';
import 'Frontend/generated/jar-resources/vaadin-grid-flow-selection-column.js';
import '@vaadin/radio-group/src/vaadin-radio-group.js';
import '@vaadin/password-field/src/vaadin-password-field.js';
import '@vaadin/radio-group/src/vaadin-radio-button.js';
import '@vaadin/app-layout/src/vaadin-app-layout.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import '@vaadin/tabs/src/vaadin-tab.js';
import '@vaadin/context-menu/src/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/contextMenuConnector.js';
import 'Frontend/generated/jar-resources/contextMenuTargetConnector.js';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/grid/src/vaadin-grid.js';
import '@vaadin/grid/src/vaadin-grid-column.js';
import '@vaadin/grid/src/vaadin-grid-sorter.js';
import '@vaadin/checkbox/src/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/gridConnector.ts';
import '@vaadin/button/src/vaadin-button.js';
import 'Frontend/generated/jar-resources/buttonFunctions.js';
import '@vaadin/text-field/src/vaadin-text-field.js';
import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/text-area/src/vaadin-text-area.js';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/app-layout/src/vaadin-drawer-toggle.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/tabs/src/vaadin-tabs.js';
import '@vaadin/grid/src/vaadin-grid-column-group.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/notification/src/vaadin-notification.js';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import '@vaadin/vaadin-lumo-styles/color-global.js';
import '@vaadin/vaadin-lumo-styles/typography-global.js';
import '@vaadin/vaadin-lumo-styles/sizing.js';
import '@vaadin/vaadin-lumo-styles/spacing.js';
import '@vaadin/vaadin-lumo-styles/style.js';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';
import 'Frontend/generated/jar-resources/ReactRouterOutletElement.tsx';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === 'a51488e8b7665d1166e3d018c6b4d606b4b590cc4c108663c5ffc980534e3fa2') {
    pending.push(import('./chunks/chunk-0e9a9a1a6f205310d82b07778df228aa62b126b59bb8dcf7df2787764e5574bd.js'));
  }
  if (key === '43c7c5ffe1319e5606550dcd98d1884fafa0516cc552722a06198fc19e67ff64') {
    pending.push(import('./chunks/chunk-2607be21d1c727cbfdd77b03765463f723511b9ac12254ef1780eca7061511ff.js'));
  }
  if (key === 'fd7e4efc58973810e56d493e5417cdce887c1e658c5305903eac1ce6d76830e9') {
    pending.push(import('./chunks/chunk-d787287fae0e6096d2581951ea8df23eff1c54f0e9f051499971aa4fdddde1ce.js'));
  }
  if (key === '0484a20e88a56f1786ea1dfb46aa4e93dc5b4da6e96a55278cc05936f6ec1683') {
    pending.push(import('./chunks/chunk-5c973efafee16c5548b1faca9866016d7c234b65dfc88d9278781e638e6d3d24.js'));
  }
  if (key === 'f0e35659d270d9b5841f10efa8797fa40133ef22786dc8892c971ca77c2387b2') {
    pending.push(import('./chunks/chunk-ede92f898766995bfb9755c78581a6a3e4a96125509fdf30a624325aaf001805.js'));
  }
  if (key === '2291db899f1fc478f01e0b078b08ca78090012757e66695eb06b1db8509da4f4') {
    pending.push(import('./chunks/chunk-0e9a9a1a6f205310d82b07778df228aa62b126b59bb8dcf7df2787764e5574bd.js'));
  }
  if (key === 'f8caf57177ad1d9e5ba9744383cbebf0bed7715b9939f74ff27f6c0d49aa3e3f') {
    pending.push(import('./chunks/chunk-2b85016f1cabb717e4158dae3c8677ae41f9291654ee67baa2145b62651a1f1d.js'));
  }
  if (key === 'b3e38b891aeb8a7bc79db3f31136d16f35b0a026f1867f67d72b64363605a270') {
    pending.push(import('./chunks/chunk-ede92f898766995bfb9755c78581a6a3e4a96125509fdf30a624325aaf001805.js'));
  }
  if (key === 'abf63a8208cc6112022ac17869174e6f6a0dcfa64ab32bee72f38de782ce88d6') {
    pending.push(import('./chunks/chunk-0e9a9a1a6f205310d82b07778df228aa62b126b59bb8dcf7df2787764e5574bd.js'));
  }
  return Promise.all(pending);
}

window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}