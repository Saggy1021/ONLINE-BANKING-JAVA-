import { render, screen } from "@testing-library/react";
import { Provider } from "react-redux";
import App from "./components/root/App";
import configureStore from "./redux/reducers/configureStore";

test("renders sign in page by default", () => {
  const store = configureStore();
  render(
    <Provider store={store}>
      <App />
    </Provider>
  );
  expect(screen.getByRole("heading", { name: /sign in/i })).toBeInTheDocument();
  expect(screen.getByText(/don't have an account\? sign up/i)).toBeInTheDocument();
});
