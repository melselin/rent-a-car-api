// A small copy of the API that lives in the browser. Same addresses, same answers, sample data.
import { AxiosError } from "axios";
import { isoDay } from "../dates";

const fleet = [
  ["BMW", "X3", "White", 89, "SUV, automatic, diesel"],
  ["Renault", "Clio", "White", 35.5, "Hatchback, manual, petrol"],
  ["Mercedes", "C200d", "Grey", 95, "Saloon, automatic, diesel"],
  ["Toyota", "Corolla", "Grey", 44, "Saloon, automatic, hybrid"],
  ["Fiat", "Egea", "White", 32, "Saloon, manual, petrol"],
  ["Hyundai", "i20", "White", 36, "Hatchback, automatic, petrol"],
  ["Nissan", "Qashqai", "Grey", 58, "SUV, automatic, petrol"],
  ["Skoda", "Superb", "Black", 62, "Saloon, automatic, diesel"],
  ["Volkswagen", "Polo", "White", 38, "Hatchback, manual, petrol"],
  ["BMW", "320", "Grey", 79, "Saloon, automatic, petrol"],
  ["BMW", "520", "Black", 98, "Saloon, automatic, diesel"],
].map(([brand, model, color, dailyPrice, description], i) => ({
  id: i + 1, model, licencePlate: `34 RAC ${String(i + 1).padStart(3, "0")}`, dailyPrice, description,
  brand: { name: brand }, color: { name: color },
}));

const rental = (id, carId, startDate, endDate, mine) => {
  const car = fleet.find((c) => c.id === carId);
  const days = Math.round((Date.parse(endDate) - Date.parse(startDate)) / 86400000) + 1;
  return { id, carId, car: car.model, startDate, endDate, days, dailyPrice: car.dailyPrice, totalPrice: days * car.dailyPrice, cancelled: false, mine };
};
// three cars are already out, so a search has something to leave out
const rentals = [rental(1, 2, isoDay(0), isoDay(5)), rental(2, 7, isoDay(1), isoDay(9)), rental(3, 11, isoDay(3), isoDay(4))];
const isFree = (carId, from, to) => !rentals.some((r) => !r.cancelled && r.carId === carId && r.startDate <= to && from <= r.endDate);
const page = (items) => [200, { items, page: 0, totalPages: 1, totalItems: items.length }];

function answer({ method, url, params = {}, data }) {
  const [, resource, id] = url.split("/");
  if (resource === "cars" && id) return [200, fleet.find((c) => c.id === Number(id))];
  if (resource === "cars") return page(params.from ? fleet.filter((c) => isFree(c.id, params.from, params.to)) : fleet);
  if (method === "get") return page(rentals.filter((r) => r.mine).toReversed());
  if (method === "delete") {
    rentals.find((r) => r.id === Number(id)).cancelled = true;
    return [204];
  }
  const { carId, startDate, endDate } = JSON.parse(data);
  if (!isFree(carId, startDate, endDate)) return [409, { detail: "This car is already taken on these dates." }];
  rentals.push(rental(rentals.length + 1, carId, startDate, endDate, true));
  return [201, rentals.at(-1)];
}

export async function mockup(config) {
  await new Promise((resolve) => setTimeout(resolve, 180));
  const [status, data] = answer(config);
  const response = { status, data, headers: {}, config };
  if (status >= 400) throw new AxiosError(data.detail, String(status), config, null, response);
  return response;
}
