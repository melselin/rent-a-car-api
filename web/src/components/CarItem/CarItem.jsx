import React from "react";
import { useTranslation } from "react-i18next";
import { Col } from "reactstrap";
import { Link } from "react-router-dom";
import { euros, picture, translateColor, translateSpec } from "../../cars";
import "./car-item.css";

/** A car on a card. `free`: it can be rented on the chosen dates, so it gets a "Rent" button. */
const CarItem = ({ car, free = false }) => {
  const { t, i18n } = useTranslation("global");
  const gearbox = translateSpec(car.description, t).split(", ")[1];

  return (
    <Col xl="4" lg="6" md="6" sm="12" className="mb-5">
      <div className="car__item">
        <div className="car__img">
          <img src={picture(car)} alt={`${car.brand.name} ${car.model}`} className="w-100" />
        </div>
        <div className="car__item-content mt-4">
          <h4 className="section__title text-center">{car.brand.name}</h4>
          <h6 className="rent__price text-center">
            {euros(car.dailyPrice, i18n.language)} <span>/ {t("app.day")}</span>
          </h6>
          <div className="car__item-info d-flex align-items-center justify-content-between mt-3 mb-4">
            <span className="d-flex align-items-center gap-1"><i className="ri-car-line"></i> {car.model}</span>
            <span className="d-flex align-items-center gap-1"><i className="ri-palette-line"></i> {translateColor(car.color, t)}</span>
            {gearbox && <span className="d-flex align-items-center gap-1"><i className="ri-settings-2-line"></i> {gearbox}</span>}
          </div>
          <div className="car__item__buttons">
            {free && <Link className="car__item-btn car__btn-rent" to={`/reservation/${car.id}`}>{t("app.rent")}</Link>}
            <Link className={`car__item-btn ${free ? "car__btn-details" : "car__btn-details-full-size"}`} to={`/cars/${car.id}`}>{t("app.details")}</Link>
          </div>
        </div>
      </div>
    </Col>
  );
};

export default CarItem;
