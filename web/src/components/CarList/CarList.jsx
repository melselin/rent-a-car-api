import React, { useState } from "react";
import { useTranslation } from "react-i18next";
import { translateColor } from "../../cars";
import CarItem from "../CarItem/CarItem";
import "./car-list.css";

/** The whole fleet, with filters by brand, model and colour. Nothing chosen in a group means everything. */
function CarList({ cars }) {
  const { t } = useTranslation("global");
  const [chosen, setChosen] = useState({ brands: [], models: [], colors: [] });

  const groups = {
    brands: (car) => car.brand.name,
    models: (car) => car.model,
    colors: (car) => translateColor(car.color, t),
  };
  const toggle = (group, value) =>
    setChosen((now) => ({
      ...now,
      [group]: now[group].includes(value) ? now[group].filter((v) => v !== value) : [...now[group], value],
    }));
  const shown = cars.filter((car) =>
    Object.entries(groups).every(([group, read]) => chosen[group].length === 0 || chosen[group].includes(read(car))));

  return (
    <div className="car-list-content">
      <div className="car-filters">
        {Object.entries(groups).map(([group, read]) => (
          <div className="filter-group" key={group}>
            <h4>{t(`app.${group}`)}</h4>
            <div className="filter-button-group">
              {[...new Set(cars.map(read))].sort((a, b) => a.length - b.length).map((value) => (
                <button type="button" key={value} aria-pressed={chosen[group].includes(value)}
                  className={chosen[group].includes(value) ? "clicked" : ""} onClick={() => toggle(group, value)}>{value}</button>
              ))}
            </div>
          </div>
        ))}
      </div>
      <div className="filtered-car-list">
        {shown.map((car) => <CarItem car={car} key={car.id} />)}
        {cars.length > 0 && shown.length === 0 && <p>{t("app.noMatch")}</p>}
      </div>
    </div>
  );
}

export default CarList;
