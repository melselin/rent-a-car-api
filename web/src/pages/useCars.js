import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { toast } from "react-toastify";
import { explain, getCar, searchCars } from "../api/client";

function useAnswer(ask, start, key) {
  const { t } = useTranslation("global");
  const [answer, setAnswer] = useState(start);
  useEffect(() => {
    let left = false;
    ask().then((data) => !left && setAnswer(data)).catch((error) => !left && toast.error(explain(error, t)));
    return () => { left = true; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [key]);
  return answer;
}

/** Every car, or only the ones that are free on these dates. Null until the API answers. */
export const useCars = (from, to) => useAnswer(() => searchCars(from ? { from, to } : {}), null, `${from} ${to}`);
export const useCar = (id) => useAnswer(() => getCar(id), null, id);
