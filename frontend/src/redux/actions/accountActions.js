import * as actionTypes from "./actionTypes";
import axios from "axios";
import { API_BASE_URL } from "../../config/api";

function getAuthToken() {
  try {
    const userInfo = JSON.parse(localStorage.getItem("userInfo"));
    return userInfo?.access_token || null;
  } catch {
    return null;
  }
}

export function changeAccount(account) {
  return { type: actionTypes.CHANGE_ACCOUNT, payload: account };
}

export function getAccountsSuccess(accounts) {
  return { type: actionTypes.GET_ACCOUNTS_SUCCESS, payload: accounts };
}

export function getTotalBalanceSuccess(balance){
  return {type: actionTypes.GET_TOTAL_BALANCE_SUCCESS, payload: balance}
}

export function getTransactionHistorySuccess(history){
  return {type: actionTypes.GET_TRANSACTION_HISTORY_SUCCESS, payload: history}
}

export function getAccounts() {
  const accessToken = getAuthToken();
  if (!accessToken) {
    return () => {};
  }

  return function (dispatch) {
    const apiUrl = `${API_BASE_URL}/app/dashboard`;
    axios
      .get(apiUrl, {
        headers: {
          "Content-Type": "application/json",
          Authorization: "Bearer " + accessToken,
        },
      })
      .then((response) =>
        dispatch(getAccountsSuccess(response.data.userAccounts))
      )
      .catch((error) => {
        console.error(error);
      });
  };
}

export function getTotalBalance() {
  const accessToken = getAuthToken();
  if (!accessToken) {
    return () => {};
  }

  return function (dispatch) {
    const apiUrl = `${API_BASE_URL}/app/dashboard`;
    axios
      .get(apiUrl, {
        headers: {
          "Content-Type": "application/json",
          Authorization: "Bearer " + accessToken,
        },
      })
      .then((response) =>
        dispatch(getTotalBalanceSuccess(response.data.totalBalance))
      )
      .catch((error) => {
        console.error(error);
      });
  };
}

export function getTransactionHistory() {
  const accessToken = getAuthToken();
  if (!accessToken) {
    return () => {};
  }

  return function (dispatch) {
    const apiUrl = `${API_BASE_URL}/app/transaction_history`;
    axios
      .get(apiUrl, {
        headers: {
          "Content-Type": "application/json",
          Authorization: "Bearer " + accessToken,
        },
      })
      .then((response) =>
        dispatch(getTransactionHistorySuccess(response.data.transaction_history))
      )
      .catch((error) => {
        console.error(error);
      });
  };
}




