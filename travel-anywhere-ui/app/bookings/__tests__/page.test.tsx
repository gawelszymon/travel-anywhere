import {fireEvent, render, screen, waitFor} from "@testing-library/react";
import axios from "axios";
import Bookings from "../page";
import {useAuthenticatedAxios} from "@/components/AuthenticatedAxios";

jest.mock("@/components/AuthenticatedAxios", () => ({
    useAuthenticatedAxios: jest.fn(),
}));

let apiData: unknown;
let apiError: Error | undefined;
const axiosInstance = axios.create({
    adapter: async (config) => {
        if (apiError) {
            throw apiError;
        }
        return {
            data: apiData,
            status: 200,
            statusText: "OK",
            headers: {},
            config,
        };
    },
});
let mockGet: jest.SpyInstance;

describe("Bookings page", () => {
    beforeEach(() => {
        apiData = undefined;
        apiError = undefined;
        mockGet = jest.spyOn(axiosInstance, "get");
        jest.mocked(useAuthenticatedAxios).mockReturnValue(axiosInstance);
    });

    afterEach(() => {
        jest.restoreAllMocks();
    });

    it("loads and displays bookings returned by the API", async () => {
        apiData = [{
            id: "booking-1",
            hotelId: "hotel-1",
            hotelName: "Sample Grand Hotel",
            firstName: "Ava",
            lastName: "Stone",
            birthDate: "2000-01-01",
            email: "ava@example.com",
            startDate: "2099-06-10",
            endDate: "2099-06-12",
            numberOfGuests: 2,
        }];

        render(<Bookings/>);

        expect(await screen.findByText("Sample Grand Hotel")).toBeInTheDocument();
        expect(screen.getByText("From 2099-06-10 to 2099-06-12, for 2 guests")).toBeInTheDocument();
        expect(mockGet).toHaveBeenCalledWith("http://localhost:8080/booking");
    });

    it("shows the empty state when the API returns no bookings", async () => {
        apiData = [];

        render(<Bookings/>);

        expect(await screen.findByText("No bookings found...")).toBeInTheDocument();
    });

    it("shows a dismissible error when the API request fails", async () => {
        apiError = new Error("network unavailable");
        jest.spyOn(console, "log").mockImplementation(() => undefined);

        render(<Bookings/>);

        expect(await screen.findByText("Error! Can't get Bookings!")).toBeInTheDocument();
        fireEvent.click(screen.getByLabelText("Close alert"));
        await waitFor(() => expect(screen.queryByText("Error! Can't get Bookings!")).not.toBeInTheDocument());
    });
});
