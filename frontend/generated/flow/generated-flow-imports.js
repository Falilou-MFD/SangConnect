import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import '@vaadin/polymer-legacy-adapter/style-modules.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/comboBoxConnector.js';
import 'Frontend/generated/jar-resources/vaadin-grid-flow-selection-column.js';
import '@vaadin/radio-group/src/vaadin-radio-group.js';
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
  if (key === 'fd7e4efc58973810e56d493e5417cdce887c1e658c5305903eac1ce6d76830e9') {
    pending.push(import('./chunks/chunk-5c973efafee16c5548b1faca9866016d7c234b65dfc88d9278781e638e6d3d24.js'));
  }
  if (key === '43c7c5ffe1319e5606550dcd98d1884fafa0516cc552722a06198fc19e67ff64') {
    pending.push(import('./chunks/chunk-d84a2cf066091e88c81157200717d8a610b4555568fa00eed43a5d003f16754f.js'));
  }
  if (key === 'abf63a8208cc6112022ac17869174e6f6a0dcfa64ab32bee72f38de782ce88d6') {
    pending.push(import('./chunks/chunk-d84a2cf066091e88c81157200717d8a610b4555568fa00eed43a5d003f16754f.js'));
  }
  if (key === 'b3e38b891aeb8a7bc79db3f31136d16f35b0a026f1867f67d72b64363605a270') {
    pending.push(import('./chunks/chunk-c9e09eb61c883542a828e6898ef11ad6d8ebf5eca2a61ab05f1888c45d678d45.js'));
  }
  if (key === '2291db899f1fc478f01e0b078b08ca78090012757e66695eb06b1db8509da4f4') {
    pending.push(import('./chunks/chunk-d84a2cf066091e88c81157200717d8a610b4555568fa00eed43a5d003f16754f.js'));
  }
  if (key === 'a51488e8b7665d1166e3d018c6b4d606b4b590cc4c108663c5ffc980534e3fa2') {
    pending.push(import('./chunks/chunk-d84a2cf066091e88c81157200717d8a610b4555568fa00eed43a5d003f16754f.js'));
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