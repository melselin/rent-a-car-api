import React from "react";
import { FormGroup } from "reactstrap";
import { Formik, Form } from "formik";
import * as Yup from "yup";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { isoDay } from "../../dates";
import { datesChosen } from "../../store/rentalSlice";
import FormInput from "../FormInput/FormInput";
import "./find-car-form.css";

const FindCarForm = () => {
  const { t } = useTranslation("global");
  const dates = useSelector((store) => store.rental);
  const dispatch = useDispatch();
  const navigate = useNavigate();

  const validationSchema = Yup.object().shape({
    from: Yup.string().required(t("app.needStart")).test("past", t("app.past"), (from) => !from || from >= isoDay()),
    to: Yup.string().required(t("app.needEnd")).test("order", t("app.order"), (to, { parent }) => !to || !parent.from || to >= parent.from),
  });
  const onSubmit = (values) => {
    dispatch(datesChosen(values));
    navigate("/rentable-cars");
  };

  return (
    <Formik initialValues={dates} validationSchema={validationSchema} onSubmit={onSubmit}>
      <Form className="form" noValidate>
        <div className="d-flex align-items-start justify-content-between flex-wrap">
          <FormInput formGroupClass="booking__form d-inline-block ms-1 me-1" type="date" name="from" label={t("app.start")} />
          <FormInput formGroupClass="booking__form d-inline-block ms-1 me-1" type="date" name="to" label={t("app.end")} />
          <FormGroup className="form__group">
            <button type="submit" className="btn find__car-btn">{t("home.FindCar")}</button>
          </FormGroup>
        </div>
      </Form>
    </Formik>
  );
};

export default FindCarForm;
