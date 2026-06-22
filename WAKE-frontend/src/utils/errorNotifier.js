import { MessageBox } from "element-ui";

let activeErrorPopup = null;

export function showErrorPopup(message, title = "异常提示") {
  const content = message || "系统异常，请稍后重试";

  if (activeErrorPopup) {
    return activeErrorPopup;
  }

  activeErrorPopup = MessageBox.alert(content, title, {
    confirmButtonText: "确定",
    type: "error"
  }).finally(() => {
    activeErrorPopup = null;
  });

  return activeErrorPopup;
}
