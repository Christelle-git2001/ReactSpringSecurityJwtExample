import { fireEvent, render, screen } from "@testing-library/react";
import ThemeToggle from "../../component/Design/ThemeToggle.jsx";

jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key) => key }) }));

describe("ThemeToggle", () => {
    beforeEach(() => {
        localStorage.clear();
        document.documentElement.removeAttribute("data-theme");
        document.documentElement.style.colorScheme = "";
    });

    it("restaure le thème enregistré et synchronise les contrôles", () => {
        localStorage.setItem("ik-theme", "dark");
        render(
            <>
                <ThemeToggle />
                <ThemeToggle />
            </>
        );

        const [desktopToggle, mobileToggle] = screen.getAllByRole("switch");
        expect(desktopToggle).toBeChecked();
        expect(mobileToggle).toBeChecked();

        fireEvent.click(desktopToggle);

        expect(document.documentElement).toHaveAttribute("data-theme", "light");
        expect(document.documentElement.style.colorScheme).toBe("light");
        expect(localStorage.getItem("ik-theme")).toBe("light");
        expect(mobileToggle).not.toBeChecked();

        fireEvent.click(mobileToggle);

        expect(document.documentElement).toHaveAttribute("data-theme", "dark");
        expect(localStorage.getItem("ik-theme")).toBe("dark");
        expect(desktopToggle).toBeChecked();
    });
});
