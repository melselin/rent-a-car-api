/** "2027-01-31", some days from today, in the visitor's own time zone. */
export function isoDay(fromToday = 0) {
  const d = new Date();
  d.setDate(d.getDate() + fromToday);
  return [d.getFullYear(), String(d.getMonth() + 1).padStart(2, "0"), String(d.getDate()).padStart(2, "0")].join("-");
}

export const showDay = (iso, language) =>
  new Date(`${iso}T12:00`).toLocaleDateString(language === "en" ? "en-GB" : language, { day: "numeric", month: "short", year: "numeric" });
