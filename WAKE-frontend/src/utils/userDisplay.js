const USER_OBJECT_SUFFIXES = ["", "User", "Info", "Profile"];
const USER_PRIMARY_KEYS = ["nickname", "nickName", "displayName", "username", "name"];
const USER_SECONDARY_KEYS = ["email", "phone"];

function isObject(value) {
  return value && typeof value === "object" && !Array.isArray(value);
}

function firstNonEmptyValue(source, keys) {
  return keys.map((key) => source && source[key]).find((value) => value !== undefined && value !== null && value !== "");
}

export function resolveUserDisplay(record, roleKey) {
  const user =
    USER_OBJECT_SUFFIXES.map((suffix) => record[`${roleKey}${suffix}`]).find((value) => isObject(value)) || {};
  const id = record[`${roleKey}Id`] || user.id || "";
  const primary =
    firstNonEmptyValue(record, [
      `${roleKey}Nickname`,
      `${roleKey}NickName`,
      `${roleKey}DisplayName`,
      `${roleKey}Username`,
      `${roleKey}Name`
    ]) || firstNonEmptyValue(user, USER_PRIMARY_KEYS);
  const secondary =
    firstNonEmptyValue(record, [`${roleKey}Email`, `${roleKey}Phone`]) || firstNonEmptyValue(user, USER_SECONDARY_KEYS);

  return {
    primary: primary || (id ? `用户 #${id}` : "未提供"),
    secondary: secondary || "",
    id
  };
}
