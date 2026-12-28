import React from "react";
import { useTranslation } from "react-i18next";
import { Container, Row, Col } from "reactstrap";
import { useParams } from "react-router-dom";
import Helmet from "../../components/Helmet/Helmet";
import CommonSection from "../../components/CommonSection/CommonSection";
import InfoRow from "../../components/InfoRow";
import { euros, picture, translateColor, translateSpec } from "../../cars";
import { useCar } from "../useCars";

const CarDetails = () => {
  const { t, i18n } = useTranslation("global");
  const car = useCar(useParams().id);

  return (
    <Helmet title={car?.model}>
      <CommonSection title={t("app.carDetails")} />
      {car && (
        <section>
          <Container>
            <Row className="align-items-center">
              <Col lg="6"><div className="car-image-card"><img className="car-image" src={picture(car)} alt="" /></div></Col>
              <Col lg="6">
                <div className="car-details-card">
                  <h3 className="card-title text-center">{car.brand.name} {car.model}</h3>
                  <InfoRow name={t("app.daily")}>{euros(car.dailyPrice, i18n.language)}</InfoRow>
                  <InfoRow name={t("app.color")}>{translateColor(car.color, t)}</InfoRow>
                  {car.description && <InfoRow name={t("app.spec")}>{translateSpec(car.description, t)}</InfoRow>}
                  <InfoRow name={t("app.plate")}>{car.licencePlate}</InfoRow>
                </div>
              </Col>
            </Row>
          </Container>
        </section>
      )}
    </Helmet>
  );
};

export default CarDetails;
