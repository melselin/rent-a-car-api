import React from "react";
import { useTranslation } from "react-i18next";
import { useSelector } from "react-redux";
import { Container, Row, Col } from "reactstrap";
import { Navigate, useParams } from "react-router-dom";
import Helmet from "../../components/Helmet/Helmet";
import CommonSection from "../../components/CommonSection/CommonSection";
import PaymentMethod from "../../components/PaymentMethod/PaymentMethod";
import { euros, picture, translateColor, translateSpec } from "../../cars";
import { showDay } from "../../dates";
import { useCar } from "../useCars";
import "./reservation.css";

const Reservation = () => {
  const { t, i18n } = useTranslation("global");
  const car = useCar(useParams().id);
  const { from, to } = useSelector((store) => store.rental);
  if (!from) return <Navigate to="/home" />;

  return (
    <Helmet title={t("app.reservation")}>
      <CommonSection title={t("app.reservation")} />
      {car && (
        <section>
          <Container className="reservation-page-container">
            <Row className="align-items-center">
              <Col lg="6"><img src={picture(car)} alt="" className="w-100" /></Col>
              <Col lg="6">
                <h2 className="section__title">{car.brand.name} {car.model}</h2>
                <h6 className="rent__price fw-bold fs-4 my-3">{euros(car.dailyPrice, i18n.language)} / {t("app.day")}</h6>
                <ul className="reservation-facts">
                  <li><i className="ri-calendar-line"></i> {showDay(from, i18n.language)} – {showDay(to, i18n.language)}</li>
                  {car.description && <li><i className="ri-settings-2-line"></i> {translateSpec(car.description, t)}</li>}
                  <li><i className="ri-palette-line"></i> {translateColor(car.color, t)}</li>
                  <li><i className="ri-roadster-line"></i> {car.licencePlate}</li>
                </ul>
                <div className="payment__info mt-4">
                  <h5 className="mb-0 fw-bold text-end">{t("app.payment")}</h5>
                  <PaymentMethod car={car} />
                </div>
              </Col>
            </Row>
          </Container>
        </section>
      )}
    </Helmet>
  );
};

export default Reservation;
