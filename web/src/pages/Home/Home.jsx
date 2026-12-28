import React from "react";
import { useTranslation } from "react-i18next";
import { Container, Row, Col } from "reactstrap";
import HeroSlider from "../../components/HeroSlider/HeroSlider";
import Helmet from "../../components/Helmet/Helmet";
import FindCarForm from "../../components/FindCarForm/FindCarForm";
import AboutSection from "../../components/AboutSection/AboutSection";
import ServicesList from "../../components/ServiceList/ServicesList";
import CarItem from "../../components/CarItem/CarItem";
import { useCars } from "../useCars";

const Home = () => {
  const { t } = useTranslation("global");
  const cars = useCars();

  return (
    <Helmet title={t("header.Home")}>
      <section className="p-0 hero__slider-section">
        <HeroSlider />
        <div className="hero__form">
          <Container>
            <Row className="form__row">
              <Col lg="4" md="4"><div className="find__cars-left"><h1>{t("home.Find")}</h1></div></Col>
              <Col lg="8" md="8" sm="12"><FindCarForm /></Col>
            </Row>
          </Container>
        </div>
      </section>

      <AboutSection />

      <section>
        <Container>
          <Row>
            <Col lg="12" className="mb-5 text-center">
              <h6 className="section__subtitle">{t("home.See")}</h6>
              <h2 className="section__title">{t("home.Popular")}</h2>
            </Col>
            <ServicesList />
          </Row>
        </Container>
      </section>

      <section>
        <Container>
          <Row>
            <Col lg="12" className="text-center mb-5">
              <h6 className="section__subtitle">{t("home.Come")}</h6>
              <h2 className="section__title">{t("home.Hot")}</h2>
            </Col>
            {cars?.slice(0, 3).map((car) => <CarItem car={car} key={car.id} />)}
          </Row>
        </Container>
      </section>
    </Helmet>
  );
};

export default Home;
