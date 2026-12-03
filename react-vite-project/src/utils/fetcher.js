import mergeHeaders from "./mergeheader";
import BASE_URL from "../config/Config.jsx";

async function fetcher(input, options) {
  const token = localStorage.getItem("token");
  const defaultHeaders = token ? { Authorization: `Bearer ${token}` } : {};
  const headers = mergeHeaders(defaultHeaders, options?.headers);
  const fetchOptions = { ...options, headers };
  const path = input.replace(/^\//, "");
  const url = `${BASE_URL}/${path}`;
  return fetch(url, fetchOptions);
}

export default fetcher;
