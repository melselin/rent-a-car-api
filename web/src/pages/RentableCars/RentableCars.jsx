import React, { useState } from "react";
import { useTranslation } from "react-i18next";
import { useSelector } from "react-redux";
import { Navigate } from "react-router-dom";
import { Container, Row, Col } from "reactstrap";
import CarItem from "../../components/CarItem/CarItem";
import Helmet from "../../components/Helmet/Helmet";
import CommonSection from "../../components/CommonSection/CommonSection";
import { translateColor } from "../../cars";
import { showDay } from "../../dates";
import { useCars } from "../useCars";

function RentableCars() {
  const { t, i18n } = useTranslation("global");
  const { from, to } = useSelector((store) => store.rental);
  const cars = useCars(from, to);
  const [sort, setSort] = useState("");
  const [color, setColor] = useState("");
  if (!from) return <Navigate to="/home" />;

  const direction = { low: 1, high: -1 }[sort] ?? 0;
  const shown = (cars ?? []).filter((car) => !color || car.color.name === color)
    .sort((a, b) => direction * (a.dailyPrice - b.dailyPrice));

  return (
    <Helmet title={t("app.rentable")}>
      <CommonSection title={t("app.rentable")} />
      <Container>
        <Row>
          <Col lg="12">
            <div className="d-flex flex-wrap align-items-center gap-3 mb-5">
              <span className="me-auto">{showDay(from, i18n.language)} – {showDay(to, i18n.language)}</span>
              <span className="d-flex align-items-center gap-2"><i className="ri-sort-asc"></i> {t("app.sort")}</span>
              <select aria-label={t("app.sort")} value={sort} onChange={(e) => setSort(e.target.value)}>
                <option value="">{t("app.choose")}</option>
                <option value="low">{t("app.low")}</option>
                <option value="high">{t("app.high")}</option>
              </select>
              <select aria-label={t("app.color")} value={color} onChange={(e) => setColor(e.target.value)}>
                <option value="">{t("app.color")}</option>
                {[...new Map((cars ?? []).map((car) => [car.color.name, car.color])).values()].map((c) => (
                  <option key={c.name} value={c.name}>{translateColor(c, t)}</option>
                ))}
              </select>
            </div>
          </Col>
          {shown.map((car) => <CarItem car={car} key={car.id} free />)}
          {cars?.length === 0 && <p className="mb-5">{t("app.noneFree")}</p>}
        </Row>
      </Container>
    </Helmet>
  );
}

export default RentableCars;
