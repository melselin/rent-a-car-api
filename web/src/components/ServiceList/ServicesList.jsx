import React from "react";
import { useTranslation } from "react-i18next";
import { Col } from "reactstrap";
import "./services-list.css";

const icons = { 3: "ri-roadster-line", 4: "ri-timer-flash-line", 5: "ri-map-pin-line" };

const ServicesList = () => {
  const { t } = useTranslation("global");
  return Object.entries(icons).map(([id, icon]) => (
    <Col lg="4" md="4" sm="6" className="mb-3" key={id}>
      <div className="service__item">
        <span className="mb-3 d-inline-block"><i className={icon} /></span>
        <h6>{t(`services.${id}.t`)}</h6>
        <p className="section__description">{t(`services.${id}.d`)}</p>
      </div>
    </Col>
  ));
};

export default ServicesList;
