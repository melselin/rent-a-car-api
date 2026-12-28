const files = import.meta.glob("./assets/img/*.webp", { eager: true, import: "default" });

/** The picture whose name ends with the model: "Clio" finds renault-clio.webp. Undefined for a car without one. */
export const picture = (car) =>
  Object.entries(files).find(([name]) => name.endsWith(`-${car.model.toLowerCase()}.webp`))?.[1];

export const euros = (amount, language) =>
  new Intl.NumberFormat(language === "en" ? "en-GB" : language, { style: "currency", currency: "EUR" }).format(amount);

/** "Saloon, manual, petrol" in the visitor's language. Words without a translation stay as they are. */
export const translateSpec = (description, t) =>
  (description ?? "").split(", ").map((word) => t(`spec.${word.toLowerCase()}`, word)).join(", ");
export const translateColor = (color, t) => t(`colors.${color.name.toLowerCase()}`, color.name);
