import React, { useEffect } from "react";
import { useTranslation } from "react-i18next";
import { useDispatch } from "react-redux";
import { Link, Navigate, useLocation } from "react-router-dom";
import { MOCKUP } from "../../api/client";
import Helmet from "../../components/Helmet/Helmet";
import CommonSection from "../../components/CommonSection/CommonSection";
import InfoRow from "../../components/InfoRow";
import { euros, picture } from "../../cars";
import { showDay } from "../../dates";
import { datesCleared } from "../../store/rentalSlice";
import "./order-complete.css";

function OrderComplete() {
  const { t, i18n } = useTranslation("global");
  const { rental, car } = useLocation().state ?? {};
  const dispatch = useDispatch();
  useEffect(() => { dispatch(datesCleared()); }, [dispatch]);
  if (!rental) return <Navigate to="/home" />;

  return (
    <Helmet title={t("app.done")}>
      <CommonSection title={t("app.done")} />
      <h4 className="text-center mb-4 px-3">{t(MOCKUP ? "app.doneMockup" : "app.doneText")}</h4>
      <div className="order-complete-container container">
        <div className="order-information-card">
          <div className="car-details-card">
            <h3 className="card-title text-center">{t("app.carDetails")}</h3>
            <InfoRow name={t("app.brand")}>{car.brand.name}</InfoRow>
            <InfoRow name={t("app.model")}>{car.model}</InfoRow>
            <InfoRow name={t("app.plate")}>{car.licencePlate}</InfoRow>
          </div>
          <div className="car-image-card"><img className="car-image" src={picture(car)} alt="" /></div>
          <div className="car-details-card">
            <h3 className="card-title text-center">{t("app.rentalDetails")}</h3>
            <InfoRow name={t("app.start")}>{showDay(rental.startDate, i18n.language)}</InfoRow>
            <InfoRow name={t("app.end")}>{showDay(rental.endDate, i18n.language)}</InfoRow>
            <InfoRow name={t("app.days")}>{rental.days}</InfoRow>
            <InfoRow name={t("app.total")}>{euros(rental.totalPrice, i18n.language)}</InfoRow>
          </div>
        </div>
      </div>
      <p className="text-center mb-5"><Link className="text-link" to="/rentals">{t("app.myRentals")}</Link></p>
    </Helmet>
  );
}

export default OrderComplete;
