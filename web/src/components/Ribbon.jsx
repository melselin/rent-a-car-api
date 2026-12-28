import React from "react";
import { useTranslation } from "react-i18next";

/** Says on every page of the mockup that it is one, and leads back to the project. */
const Ribbon = () => {
  const { t, i18n } = useTranslation("global");
  return (
    <p className="ribbon">
      <b>{t("app.mock")}</b> <span>{t("app.mockText")}</span>{" "}
      <a href={i18n.language === "fr" ? "../rent-a-car-fr.html" : "../rent-a-car.html"}>{t("app.back")}</a>
    </p>
  );
};

export default Ribbon;
