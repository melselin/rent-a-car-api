import React from "react";
import { FormGroup } from "reactstrap";
import { ErrorMessage, Field } from "formik";
import "./form-input.css";

const FormInput = ({ formGroupClass = "", name, label, inputClass, type = "text", ...rest }) => (
  <FormGroup className={`height-60px ${formGroupClass}`}>
    <label htmlFor={name}>{label}</label>
    <Field type={type} id={name} name={name} className={inputClass} {...rest} />
    <ErrorMessage name={name}>{(message) => <span className="text-danger" role="alert">{message}</span>}</ErrorMessage>
  </FormGroup>
);

export default FormInput;
