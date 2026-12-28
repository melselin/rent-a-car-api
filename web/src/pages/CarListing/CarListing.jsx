import React from "react";
import { useTranslation } from "react-i18next";
import Helmet from "../../components/Helmet/Helmet";
import CommonSection from "../../components/CommonSection/CommonSection";
import CarList from "../../components/CarList/CarList";
import { useCars } from "../useCars";
import "./car-listing.css";

const CarListing = () => {
  const { t } = useTranslation("global");
  const cars = useCars();
  return (
    <Helmet title={t("header.Cars")}>
      <CommonSection title={t("header.Cars")} />
      <div className="car-listing"><CarList cars={cars ?? []} /></div>
    </Helmet>
  );
};

export default CarListing;
