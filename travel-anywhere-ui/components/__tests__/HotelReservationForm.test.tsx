import {fireEvent, render, screen, waitFor} from "@testing-library/react";
import HotelReservationForm, {FormDataType} from "../HotelReservationForm";

describe("HotelReservationForm", () => {
    it("shows required-field validation and does not submit an empty form", async () => {
        const onSubmit = jest.fn();
        render(<HotelReservationForm error={null} onSubmit={onSubmit}/>);

        fireEvent.click(screen.getByRole("button", {name: "Submit"}));

        expect(await screen.findAllByText("Required")).not.toHaveLength(0);
        fireEvent.change(screen.getByLabelText("Email"), {target: {value: "not-an-email"}});
        fireEvent.click(screen.getByRole("button", {name: "Submit"}));
        expect(await screen.findByText("Invalid email address")).toBeInTheDocument();
        expect(onSubmit).not.toHaveBeenCalled();
    });

    it("rejects a stay whose end date is before its start date", async () => {
        const onSubmit = jest.fn();
        render(<HotelReservationForm error={null} onSubmit={onSubmit}/>);

        fireEvent.change(screen.getByLabelText("First name"), {target: {value: "Ava"}});
        fireEvent.change(screen.getByLabelText("Last name"), {target: {value: "Stone"}});
        fireEvent.change(screen.getByLabelText("Birth Date"), {target: {value: "2000-01-01"}});
        fireEvent.change(screen.getByLabelText("Email"), {target: {value: "ava@example.com"}});
        fireEvent.change(screen.getByLabelText("Start Date"), {target: {value: "2099-06-10"}});
        fireEvent.change(screen.getByLabelText("End Date"), {target: {value: "2099-06-09"}});
        fireEvent.change(screen.getByLabelText("Number Of Guests"), {target: {value: "2"}});
        fireEvent.click(screen.getByRole("button", {name: "Submit"}));

        expect(await screen.findByText("End date must be after start date")).toBeInTheDocument();
        expect(onSubmit).not.toHaveBeenCalled();
    });

    it("submits a valid reservation with parsed date and guest values", async () => {
        const onSubmit = jest.fn<void, [FormDataType]>();
        render(<HotelReservationForm error={null} onSubmit={onSubmit}/>);

        fireEvent.change(screen.getByLabelText("First name"), {target: {value: "Ava"}});
        fireEvent.change(screen.getByLabelText("Last name"), {target: {value: "Stone"}});
        fireEvent.change(screen.getByLabelText("Birth Date"), {target: {value: "2000-01-01"}});
        fireEvent.change(screen.getByLabelText("Email"), {target: {value: "ava@example.com"}});
        fireEvent.change(screen.getByLabelText("Start Date"), {target: {value: "2099-06-10"}});
        fireEvent.change(screen.getByLabelText("End Date"), {target: {value: "2099-06-12"}});
        fireEvent.change(screen.getByLabelText("Number Of Guests"), {target: {value: "2"}});
        fireEvent.click(screen.getByRole("button", {name: "Submit"}));

        await waitFor(() => expect(onSubmit).toHaveBeenCalledTimes(1));
        expect(onSubmit.mock.calls[0][0]).toMatchObject({
            firstName: "Ava",
            lastName: "Stone",
            email: "ava@example.com",
            numberOfGuests: 2,
        });
        expect(onSubmit.mock.calls[0][0].startDate).toBe("2099-06-10");
        expect(onSubmit.mock.calls[0][0].endDate).toBe("2099-06-12");
    });
});
