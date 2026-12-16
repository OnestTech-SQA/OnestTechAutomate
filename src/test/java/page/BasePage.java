package page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.options.*;
import io.qameta.allure.Allure;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * BasePage class provides common methods for interacting with web elements using Playwright.
 */
public class BasePage {
    protected Page page;

    /**
     * Constructor to initialize the page object.
     *
     * @param page The Playwright Page object.
     */
    public BasePage(Page page) {
        // Set default timeout to 30 seconds
        page.setDefaultTimeout(30000);
        this.page = page;

    }

    // Method to update the page reference dynamically
    public void updatePage(Page newPage) {
        this.page = newPage;
    }

    /**
     * Retrieves locator information from a given locator name.
     *
     * @param locatorName The name of the locator.
     * @return A HashMap containing locator details such as type, locator, pages, and description.
     */

    protected String currentProjectRole;

    protected void setCurrentProjectRole(String projectRole) {

        if (projectRole == null || projectRole.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ProjectNameRole cannot be empty."
            );
        }

        this.currentProjectRole = projectRole.trim();

        System.out.println(
                "BasePage Current Project Role: " + this.currentProjectRole
        );
    }

    // Read any column from the selected project/role
    public String OT_getText(String columnName) {

        if (currentProjectRole == null ||
                currentProjectRole.trim().isEmpty()) {

            throw new IllegalStateException(
                    "Project role has not been selected."
            );
        }

        return getLocators.getLocator(
                currentProjectRole,
                columnName
        );
    }


    /**
     * Retrieves one locator from the selected ProjectNameRole row.
     *
     * IMPORTANT:
     * - locatorName is a Google Sheet column/header, e.g. "RoleButtonLocator".
     * - currentProjectRole is the value in the ProjectNameRole column, e.g. "HRM_Admin".
     *
     * The returned map preserves the keys used by the existing BasePage methods:
     * "locator" and "pages".
     */
    public HashMap<String, String> locatorMap(String locatorName) {

        if (currentProjectRole == null || currentProjectRole.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Project role has not been selected. Call OT_setProjectRoleByRow() first."
            );
        }

        if (locatorName == null || locatorName.trim().isEmpty()) {
            throw new IllegalArgumentException("Locator name cannot be null or empty.");
        }

        // Find the selected ProjectNameRole row, then read the requested column.
        String locator = getLocators.getLocator(
                currentProjectRole,
                locatorName.trim()
        );

        if (locator == null || locator.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Locator value is empty for column '" + locatorName +
                    "' and ProjectNameRole '" + currentProjectRole + "'."
            );
        }

        HashMap<String, String> locatorValue = new HashMap<>();
        locatorValue.put("locator", locator.trim());
        // The current Google Sheet structure has no separate Pages field.
        // Keep this key so existing Allure steps do not need to be changed.
        locatorValue.put("pages", currentProjectRole);

        return locatorValue;
    }


    public void loadingCheck() {
        page.waitForLoadState(LoadState.LOAD);
    }

    /**
     * Checks if the element is enabled.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is enabled, otherwise false.
     */

    public boolean OT_isEnabled(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is enabled on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isEnabled();
            } else {
                assertThat(locator).isEnabled();
            }
            return true;
        });
    }

    public boolean OT_verifyTextPresent(String text) {
        Allure.step("Verifying text is present on the screen: " + text, () -> {
            loadingCheck();
            Locator locator = page.locator("text=" + text);
            assertThat(locator).isVisible();
        });
        return false;
    }

    /**
     * Checks if the element is visible.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is visible, otherwise false.
     */
    public boolean OT_isElementVisible(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is visible on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isVisible();
            } else {
                assertThat(locator).isVisible();
            }
            return true;
        });
    }

    /**
     * Checks if the element is checked.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is checked, otherwise false.
     */
    public boolean OT_isChecked(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is isChecked() on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                return (locator.nth(index[0])).isChecked();
            } else {
                return (locator).isChecked();
            }

        });
    }

    /**
     * Checks if the element is disabled.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is disabled, otherwise false.
     */
    public boolean OT_isDisabled(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is isDisabled() on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isDisabled();
            } else {
                assertThat(locator).isDisabled();
            }
            return true;
        });
    }

    /**
     * Checks if the element is editable.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is editable, otherwise false.
     */
    public boolean OT_isEditable(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is isEditable() on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isEditable();
            } else {
                assertThat(locator).isEditable();
            }
            return true;
        });
    }

    /**
     * Checks if the element is hidden.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is hidden, otherwise false.
     */
    public boolean OT_isHidden(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is isHidden() on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isHidden();
            } else {
                assertThat(locator).isHidden();
            }
            return true;
        });
    }

    /**
     * Checks if the element is in the viewport.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is in the viewport, otherwise false.
     */
    public boolean OT_isInViewport(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is isHidden() on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isInViewport();
            } else {
                assertThat(locator).isInViewport();
            }
            return true;
        });
    }

    /**
     * Checks if the element is visible.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is visible, otherwise false.
     */
    public boolean OT_isVisible(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is isVisible() on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isVisible();
            } else {
                assertThat(locator).isVisible();
            }
            return true;
        });
    }

    /**
     * Checks if the element contains the specified text.
     *
     * @param locatorName The name of the locator.
     * @param text        The text to check.
     * @param index       Optional index for nth element.
     */
    public void OT_containsText(String locatorName, String text, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Checking if " + locatorName + " contains text " + text + " on the page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).containsText(text);
            } else {
                assertThat(locator).containsText(text);
            }
        });
    }

    /**
     * Checks if the element has the specified attribute with the given value.
     *
     * @param locatorName The name of the locator.
     * @param attribute   The attribute to check.
     * @param value       The value of the attribute.
     * @param index       Optional index for nth element.
     */
    public void OT_hasAttribute(String locatorName, String attribute, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Checking if " + locatorName + " has attribute " + attribute + " with value " + value + " on the page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).hasAttribute(attribute, value);
            } else {
                assertThat(locator).hasAttribute(attribute, value);
            }
        });
    }

    /**
     * Clicks on the element located by the given locator name.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     */
    public void OT_clickByLocator(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Click on the page " + locatorValue.get("pages") + " and performing click on " + locatorName + "(" + locatorValue.get("locator") + ")", () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).click();
            } else {
                locator.click();
            }
        });
    }

    /**
     * Clicks on the element with the specified text.
     *
     * @param yourtext The text of the locator.
     * @param index    Optional index for nth element.
     */
    public void OT_clickByText(String yourtext, Integer... index) {
        Allure.step("Clicking on element with text: " + yourtext, () -> {
            loadingCheck();
            if (index.length > 0) {
                page.getByText(yourtext).nth(index[0]).click();
            } else {
                page.getByText(yourtext).click();
            }
        });
    }

    /**
     * Fills the element located by the given locator name with the specified value.
     *
     * @param locatorName The name of the locator.
     * @param value       The value to fill.
     * @param index       Optional index for nth element.
     */
    public void OT_fillByLocator(String locatorName, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Filling text in " + locatorName + "(" + locatorValue.get("locator") + ") on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).clear();
                locator.nth(index[0]).fill(value);
                locator.nth(index[0]).dispatchEvent("input");
            } else {
                locator.clear();
                locator.fill(value);
                locator.dispatchEvent("input");
            }

        });
    }

    public String OT_validationErrorMessage(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Getting text of " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                return locator.nth(index[0]).evaluate("el => el.validationMessage")
                        .toString();
            } else {
                return locator.evaluate("el => el.validationMessage")
                        .toString();
            }
        });
    }

    public void OT_PressByLocator(String locatorName, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Filling text in " + locatorName + "(" + locatorValue.get("locator") + ") on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).press(value);
            } else {
                locator.press(value);
            }

        });
    }




    /**
     * Checks if the element exists.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element exists, otherwise false.
     */
    public boolean OT_elementExists(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " exists on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                try {
                    locator.nth(index[0]).waitFor(new Locator.WaitForOptions().setTimeout(10000));
                    return locator.nth(index[0]).count() > 0;
                } catch (Exception e) {
                    return false;
                }
            } else {
                try {
                    locator.waitFor(new Locator.WaitForOptions().setTimeout(10000));
                    return locator.count() > 0;
                } catch (Exception e) {
                    return false;
                }
            }
        });
    }


    /**
     * Fills the element located by the given placeholder with the specified value.
     *
     * @param placeholder The placeholder text of the element.
     * @param value       The value to fill.
     * @param index       Optional index for nth element.
     */
    public void OT_fillByPlaceholder(String placeholder, String value, Integer... index) {
        Allure.step("Filling text in element with placeholder " + placeholder, () -> {
            loadingCheck();
            Locator locator = page.getByPlaceholder(placeholder);
            if (index.length > 0) {
                locator.nth(index[0]).fill(value);
                locator.nth(index[0]).dispatchEvent("input");
            } else {
                locator.fill(value);
                locator.dispatchEvent("input");
            }
        });
    }

    /**
     * Selects an option from a dropdown by label.
     *
     * @param locatorName The name of the locator.
     * @param value       The value to select.
     */
    public void OT_selectByLabel(String locatorName, String value) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Selecting " + value + " from dropdown with label " + locatorValue.get("locator"), () -> {
            loadingCheck();
            page.getByLabel(locatorValue.get("locator")).selectOption(value);
        });
    }

    /**
     * Selects multiple options from a dropdown by label.
     *
     * @param locatorName The name of the locator.
     * @param values      The values to select.
     */
    public void OT_selectByLabelMultiple(String locatorName, String[] values) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Selecting multiple values from dropdown with label " + locatorValue.get("locator"), () -> {
            loadingCheck();
            page.getByLabel(locatorValue.get("locator")).selectOption(values);
        });
    }

    /**
     * Selects Drop down options from a dropdown by text.
     *
     * @param text The name of the value.
     */
    public void OT_selectDropDownByText(String text, Integer... index) {
        Allure.step("Selecting  " + text + " from dropdownList", () -> {
            loadingCheck();
            if (index.length > 0) {
                page.getByText(text, new Page.GetByTextOptions().setExact(true)).nth(index[0]).click();
            } else {
                page.getByText(text, new Page.GetByTextOptions().setExact(true)).click();
            }
        });
    }

    public void OT_clickEnterButton() {
        loadingCheck();
        Allure.step("Clicking Enter Button", () -> {
            page.keyboard().press("Enter");
        });
    }



    public String OT_GetAuthorizationCode() {
        loadingCheck();
        List<Request> requests = new ArrayList<>();
        page.context().onRequest(request -> {
            if (request.url().endsWith("/flight/api/v1/RePrice")) {
                requests.add(request);
            }
        });
        for (Request request : requests) {
            return request.headers().get("authorization");
        }
        return null;

    }

    public void OT_selectoptionByLabel(String Label, String OptionName) {
        Allure.step("Selecting option " + Label + " and option is  " + OptionName, () -> {
            loadingCheck();
            page.getByLabel(Label).selectOption(OptionName);
        });

    }


    public void OT_clickBylabel(String labelName, Integer... index) {

        Allure.step("Clicking on label: " + labelName, () -> {
            loadingCheck();
            if (index.length > 0) {
                page.getByLabel(labelName).nth(index[0]).click();
            } else {
                page.getByLabel(labelName).click();
            }
        });
    }

    public void OT_clickByTestId(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Click on the page " + locatorValue.get("pages") + " and performing click on " + locatorName + "(" + locatorValue.get("locator") + ")", () -> {
            loadingCheck();
            Locator locator = page.locator("[data-testid='" + locatorValue.get("locator") + "']");
            if (index.length > 0) {
                locator.nth(index[0]).click();
            } else {
                locator.click();
            }
        });
    }

    /**
     * it will return the count of the element
     *
     * @param locatorName name of The element which is multiple.
     */
    public int OT_CountNumberOfLocator(String locatorName, Integer... index) {
        loadingCheck();
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        int count = page.locator(locatorValue.get("locator")).count();
        Allure.step(locatorValue.get("pages") + " and " + locatorName + "(" + locatorValue.get("locator") + ")", () -> {
        });
        return count;
    }

    /**
     * Clicks on the element located by the given role and role name.
     *
     * @param role name of The element.
     * @param name set name of the role.
     */
    public void OT_clickByRole(String role, String name, Integer... index) {
        Allure.step("Clicking on element with role: " + role + " and name: " + name, () -> {
            loadingCheck();
            if (index.length > 0) {
                page.getByRole(AriaRole.valueOf(role.toUpperCase()), new Page.GetByRoleOptions().setName(name)).nth(index[0]).click();
            } else {
                page.getByRole(AriaRole.valueOf(role.toUpperCase()), new Page.GetByRoleOptions().setName(name)).click();
            }
        });
    }

    /**
     * Clicks on the element located by the given placeholder.
     *
     * @param placeholder The placeholder text of the element.
     * @param index       Optional index for nth element.
     */
    public void OT_clickByPlaceholder(String placeholder, Integer... index) {
        Allure.step("Clicking on element with placeholder: " + placeholder, () -> {
            loadingCheck();
            Locator locator = page.getByPlaceholder(placeholder);
            if (index.length > 0) {
                locator.nth(index[0]).click();
            } else {
                locator.click();
            }
        });
    }

    /**
     * Checks if the element is focused.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is focused, otherwise false.
     */
    public boolean OT_isFocused(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is focused on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isFocused();
            } else {
                assertThat(locator).isFocused();
            }
            return true;
        });
    }

    /**
     * Retrieves the text content of the element.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return The text content of the element.
     */
    public String OT_getText(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Getting text of " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                return locator.nth(index[0]).innerText();
            } else {
                return locator.innerText();
            }
        });
    }

    public String OT_getDynamicText(String locatorName, String text, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Getting text of " + locatorName + " for  " + text + " on the " + locatorValue.get("pages"), () -> {
            loadingCheck();
            String dynamicLocator = locatorValue.get("locator").replace("{dynamic}", text);
            Locator locator = page.locator(dynamicLocator);

            if (index.length > 0) {
                return locator.nth(index[0]).innerText();
            } else {
                return locator.innerText();
            }
        });
    }

    /**
     * Retrieves the value of a specified attribute of the element.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return The value of the specified attribute.
     */
    public String OT_getAttributeInputValue(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Getting attribute value " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                return locator.nth(index[0]).inputValue();
            } else {
                return locator.inputValue();
            }
        });
    }

    /**
     * Waits for the element to be present and visible.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     */
    public void OT_waitForElement(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Waiting for " + locatorName + " to be visible on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            } else {
                locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            }
        });
    }

    /**
     * Scrolls the page to bring the element into view.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     */
    public void OT_scrollToElement(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Scrolling to " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).scrollIntoViewIfNeeded();
            } else {
                locator.scrollIntoViewIfNeeded();
            }
        });
    }

    /**
     * Hovers over the element.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     */
    public void OT_hoverOverElement(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Hovering over " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).hover();
            } else {
                locator.hover();
            }
        });
    }

    /**
     * Double-clicks on the element.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     */
    public void OT_doubleClick(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Double-clicking on " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).dblclick();
            } else {
                locator.dblclick();
            }
        });
    }

    /**
     * Right-clicks on the element.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     */
    public void OT_rightClick(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Right-clicking on " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).click(new Locator.ClickOptions().setButton(MouseButton.RIGHT));
            } else {
                locator.click(new Locator.ClickOptions().setButton(MouseButton.RIGHT));
            }
        });
    }

    /**
     * Drags the element and drops it at a specified target.
     *
     * @param sourceLocatorName The name of the source locator.
     * @param targetLocatorName The name of the target locator.
     * @param index             Optional index for nth element.
     */
    public void OT_dragAndDrop(String sourceLocatorName, String targetLocatorName, Integer... index) {
        HashMap<String, String> sourceLocatorValue = locatorMap(sourceLocatorName);
        HashMap<String, String> targetLocatorValue = locatorMap(targetLocatorName);
        Allure.step("Dragging " + sourceLocatorName + " and dropping it on " + targetLocatorName + " on page " + sourceLocatorValue.get("pages"), () -> {
            loadingCheck();
            Locator sourceLocator = page.locator(sourceLocatorValue.get("locator"));
            Locator targetLocator = page.locator(targetLocatorValue.get("locator"));
            if (index.length > 0) {
                sourceLocator.nth(index[0]).dragTo(targetLocator);
            } else {
                sourceLocator.dragTo(targetLocator);
            }
        });
    }

    /**
     * Fills the element located by the given role with the specified value.
     *
     * @param role  The role of the element.
     * @param name  The name of the element.
     * @param value The value to fill.
     * @param index Optional index for nth element.
     */
    public void OT_fillByRole(String role, String name, String value, Integer... index) {
        Allure.step("Filling text in element with role " + role + " and name " + name, () -> {
            loadingCheck();
            Locator locator = page.getByRole(AriaRole.valueOf(role.toUpperCase()), new Page.GetByRoleOptions().setName(name));
            if (index.length > 0) {
                locator.nth(index[0]).fill(value);
                locator.nth(index[0]).dispatchEvent("input");
            } else {
                locator.fill(value);
                locator.dispatchEvent("input");
            }
        });
    }

    /**
     * Fills the element located by the given role with the specified value.
     *
     * @param role  The role of the element.
     * @param value The value to fill.
     * @param index Optional index for nth element.
     */
    public void OT_fillByOnlyRole(String role, String value, Integer... index) {
        Allure.step("Filling text in element with role " + role, () -> {
            loadingCheck();
            Locator locator = page.getByRole(AriaRole.valueOf(role.toUpperCase()));
            if (index.length > 0) {
                locator.nth(index[0]).fill(value);
                locator.nth(index[0]).dispatchEvent("input");
            } else {
                locator.fill(value);
                locator.dispatchEvent("input");
            }
        });
    }

    public void OT_ByOnlyRole(String role, String value, Integer... index) {
        Allure.step("Filling text in element with role " + role, () -> {
            loadingCheck();
            Locator locator = page.getByRole(AriaRole.valueOf(role.toUpperCase()));
            if (index.length > 0) {
                locator.nth(index[0]).fill(value);
                locator.nth(index[0]).dispatchEvent("input");
            } else {
                locator.fill(value);
                locator.dispatchEvent("input");
            }
        });
    }

    /**
     * Retrieves the text content of the element located by the given placeholder.
     *
     * @param locatorName The locatorName text of the element.
     * @param index       Optional index for nth element.
     * @return The text content of the element.
     */
    public String OT_getTextByLocator(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Getting text of " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            String text;
            if (index.length > 0) {
                text = locator.nth(index[0]).innerText();
            } else {
                text = locator.innerText();
            }
            Allure.addAttachment("Found Text : ", text);
            return text;
        });
    }

    /**
     * Retrieves the text content of the element located by the given placeholder.
     *
     * @param placeholder The placeholder text of the element.
     * @param index       Optional index for nth element.
     * @return The text content of the element.
     */
    public String OT_getTextByPlaceholder(String placeholder, Integer... index) {
        return Allure.step("Getting text of element with placeholder " + placeholder, () -> {
            loadingCheck();
            Locator locator = page.getByPlaceholder(placeholder);
            String text;
            if (index.length > 0) {
                text = locator.nth(index[0]).innerText();
            } else {
                text = locator.innerText();
            }
            Allure.addAttachment("Found Text : ", text);
            return text;
        });
    }

    /**
     * Retrieves the text content of the element located by the given label.
     *
     * @param label The label text of the element.
     * @param index Optional index for nth element.
     * @return The text content of the element.
     */
    public String OT_getTextByLabel(String label, Integer... index) {
        return Allure.step("Getting text of element with label " + label, () -> {
            loadingCheck();
            Locator locator = page.getByLabel(label);
            String text;
            if (index.length > 0) {
                text = locator.nth(index[0]).innerText();
            } else {
                text = locator.innerText();
            }
            Allure.addAttachment("Found Text : ", text);
            return text;
        });
    }

    /**
     * Retrieves the text content of the element located by the given role and name.
     *
     * @param role  The role of the element.
     * @param name  The name of the element.
     * @param index Optional index for nth element.
     * @return The text content of the element.
     */
    public String OT_getTextByRole(String role, String name, Integer... index) {
        return Allure.step("Getting text of element with role " + role + " and name " + name, () -> {
            loadingCheck();
            Locator locator = page.getByRole(AriaRole.valueOf(role.toUpperCase()), new Page.GetByRoleOptions().setName(name));
            String text;
            if (index.length > 0) {
                text = locator.nth(index[0]).innerText();
            } else {
                text = locator.innerText();
            }
            Allure.addAttachment("Found Text : ", text);
            return text;
        });
    }

    /**
     * Retrieves the text content of the element located by the given text.
     *
     * @param text  The text of the element.
     * @param index Optional index for nth element.
     * @return The text content of the element.
     */
    public String OT_getTextByText(String text, Integer... index) {
        return Allure.step("Getting text of element with text " + text, () -> {
            loadingCheck();
            Locator locator = page.getByText(text, new Page.GetByTextOptions().setExact(true));
            String content;
            if (index.length > 0) {
                content = locator.nth(index[0]).innerText();
            } else {
                content = locator.innerText();
            }
            Allure.addAttachment("Found Text : ", content);
            return content;
        });

    }
    public void OT_SelectOptionByValue(String locatorName, String optionValue) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Select option value '" + optionValue + "' from " + locatorName, () -> {
            Locator locator = page.locator(locatorValue.get("locator"));
            locator.selectOption(optionValue);
        });
    }

    public void OT_SelectOptionByText(String locatorName, String OptionValue) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Select Option " + locatorName + " from the " + OptionValue, () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            locator.getByText(OptionValue).click();

        });
    }

    /**
     * Scrolls to the bottom of the page.
     */
    public void OT_scrollToBottom() {
        Allure.step("Scrolling to the bottom of the page", () -> {
            loadingCheck();
            page.evaluate("window.scrollTo(0, document.body.scrollHeight)");
        });
    }

    public void OT_fillByLocatorAndPlaceholderForContentFrame(String locatorName, String placeholder, String value) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Filling element with locator " + locatorName + " and placeholder: " + placeholder + " using contentFrame and input value " + value, () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            locator.contentFrame().getByPlaceholder(placeholder).fill(value);
        });
    }

    public void OT_fillByLocatorAndLabelForContentFrame(String locatorName, String label, String value) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Filling element with locator " + locatorName + " and label: " + label + " using contentFrame and input value " + value, () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            locator.contentFrame().getByLabel(label).fill(value);
        });
    }

    public void OT_SelectOptionBylabel(String PageLabel, String OptionValue) {
        Allure.step("Select Option " + OptionValue + " from the " + PageLabel, () -> {
            loadingCheck();
            page.getByLabel(PageLabel, new Page.GetByLabelOptions().setExact(false)).selectOption(OptionValue);

        });
    }

    public void OT_fillByFrameIdAndLocatorForIframe(String IframeIDName, String locatorName, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        HashMap<String, String> frameid = locatorMap(IframeIDName);
        Allure.step("Filling element with iframeID " + IframeIDName + " and locatorName: " + locatorName + " using contentFrame and input value " + value, () -> {
            loadingCheck();
            Locator iframeLocator = page.locator(frameid.get("locator"));
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                iframeLocator.contentFrame().locator(locator).fill(value);
            } else {
                iframeLocator.contentFrame().locator(locator).fill(value);
            }

        });
    }

    public void OT_clickByDynamicLocator(String locatorName, String text, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        String dynamicLocator = locatorValue.get("locator").replace("{dynamic}", text);
        Allure.step("Click on the page " + locatorValue.get("pages") + " and performing click on " + locatorName + "(" + dynamicLocator + ")", () -> {
            loadingCheck();
            Locator locator = page.locator(dynamicLocator);
            if (index.length > 0) {
                locator.nth(index[0]).click();
            } else {
                locator.click();
            }
        });
    }

    public void OT_uploadFileByLocator(String locatorName, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Filling text in " + locatorName + "(" + locatorValue.get("locator") + ") on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (locator.getAttribute("type").equals("file")) {
                if (index.length > 0) {
                    locator.nth(index[0]).setInputFiles(Paths.get(value));
                } else {
                    locator.setInputFiles(Paths.get(value));
                }
            } else {
                if (index.length > 0) {
                    locator.nth(index[0]).fill(value);
                    locator.nth(index[0]).dispatchEvent("input");
                } else {
                    locator.fill(value);
                    locator.dispatchEvent("input");
                }
            }
        });
    }

    public boolean OT_DynamicElementExists(String locatorName, String text, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + "=" + locatorValue.get("locator").replace("{dynamic}", text) + " exists on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator").replace("{dynamic}", text));
            if (index.length > 0) {
                return locator.nth(index[0]).count() > 0;
            } else {
                return locator.count() > 0;
            }
        });
    }

    public void OT_clickOnCoponCode(String locatorName, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Filling text in " + locatorName + "(" + locatorValue.get("locator") + ") on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).click();
                //locator.nth(index[0]).focus(); // Focus the element to ensure text can be typed
                locator.nth(index[0]).type(value);
            } else {
                locator.click();
                //locator.focus(); // Focus the element
                locator.type(value); // Type the value into the field
            }
        });

    }

    public void OT_forceClickByLocator(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Click on the page " + locatorValue.get("pages") + " and performing click on " + locatorName + "(" + locatorValue.get("locator") + ")", () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).evaluate("el=>el.click()");
            } else {
                locator.evaluate("el=>el.click()");
            }
        });
    }

    public void OT_keyboardPress(String press) {
        Allure.step("Clicking Enter Button", () -> {
            loadingCheck();
            page.keyboard().press(press);
        });
    }

    /**
     * Refreshes the current page.
     */
    public void OT_refreshPage() {
        Allure.step("Refreshing the current page", () -> {
            page.reload();
            loadingCheck();
        });
    }

    public void OT_selectAgeByLocator(String age, int... index) {
        Allure.step("Selecting age with data-testid: 'age-" + age + "'", () -> {
            loadingCheck();
            String selector = "//div[@data-testid='age-" + age + "']";

            if (index.length > 0) {
                page.locator(selector).nth(index[0]).click();
            } else {
                page.locator(selector).click();
            }
        });
    }

    /**
     * Waits for the element to become invisible.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     */
    public void OT_waitForInvisibility(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Waiting for " + locatorName + " to become invisible on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                locator.nth(index[0]).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
            } else {
                locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
            }
        });
    }

    /**
     * Checks if the element is hidden.
     *
     * @param locatorName The name of the locator.
     * @param index       Optional index for nth element.
     * @return True if the element is hidden, otherwise false.
     */
    public boolean OT_dynamicIsHidden(String locatorName, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + " is isHidden() on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator").replace("{dynamic}", value));
            if (index.length > 0) {
                assertThat(locator.nth(index[0])).isHidden();
            } else {
                assertThat(locator).isHidden();
            }
            return true;
        });
    }

    public String OT_getValueByLocator(String locatorName, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Getting text of " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            String text;
            if (index.length > 0) {
                text = locator.nth(index[0]).inputValue();
            } else {
                text = locator.inputValue();
            }
            Allure.addAttachment("Found Text : ", text);
            return text;
        });
    }

    public String OT_getAttributeValue(String locatorName, String attribute, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Getting attribute " + attribute + " of " + locatorName + " on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));
            if (index.length > 0) {
                return locator.nth(index[0]).getAttribute(attribute);
            } else {
                return locator.getAttribute(attribute);
            }
        });
    }

    public boolean OT_MultiDynamicElementExists(String locatorName, String text, String text1, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        return Allure.step("Checking if " + locatorName + "=" + locatorValue.get("locator").replace("{dynamic}", text) + " exists on page " + locatorValue.get("pages"), () -> {
            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator").replace("{dynamic}", text).replace("{dynamic1}", text1));
            if (index.length > 0) {
                return locator.nth(index[0]).count() > 0;
            } else {
                return locator.count() > 0;
            }
        });
    }

    public void OT_selectOptionByLocator(String locatorName, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Select value" + value + "from dropdown with lable" + locatorValue.get("locator"), () -> {
            loadingCheck();
            if (index.length > 0) {
                page.locator(locatorValue.get("locator")).nth(index[0]).selectOption(value);
            } else {
                page.locator(locatorValue.get("locator")).selectOption(value);
            }
        });
    }


    public String OT_getTextByDynamicLocator(String locatorName, String text, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        String dynamicLocator = locatorValue.get("locator").replace("{dynamic}", text);
        Allure.step("Get text on the page " + locatorValue.get("pages") + " for " + locatorName + " (" + dynamicLocator + ")", () -> {
            loadingCheck();
            if (index.length > 0) {
            }
            Locator locator = page.locator(dynamicLocator);
            locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        });

        String fullText = page.locator(dynamicLocator).textContent().trim();
        String onlyValue = fullText.replace("Status", "").trim();
        return onlyValue;
    }

    /**
     * Selects an option from a dropdown by label.
     *
     * @param locatorName The name of the locator.
     * @param value       The value to select.
     */
    public void OT_selectByLocator(String locatorName, String value, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        Allure.step("Selecting " + value + " from dropdown with label " + locatorValue.get("locator"), () -> {
            loadingCheck();
            if (index.length > 0) {
                page.locator(locatorValue.get("locator")).nth(index[0]).selectOption(value);
            } else {
                page.locator(locatorValue.get("locator")).selectOption(value);
            }
        });
    }

    public String OT_getCurrentUrl() {
        return page.url();
    }

    public boolean OT_isTextPresent(String text) {
        return Allure.step("Checking if text \"" + text + "\" is present on the page", () -> {
            try {
                loadingCheck();
                Locator locator = page.locator("text=" + text);
                locator.waitFor(new Locator.WaitForOptions().setTimeout(3000).setState(WaitForSelectorState.VISIBLE));
                return locator.isVisible();
            } catch (Exception e) {
                return false;
            }
        });
    }

    public boolean OT_isAnyTextPresent(String text) {

        return Allure.step("Checking if text \"" + text + "\" is present on the page", () -> {
            try {
                loadingCheck();

                String pageContent = page.locator("body").innerText();

                return pageContent.toLowerCase().contains(text.trim().toLowerCase());

            } catch (Exception e) {
                return false;
            }
        });
    }

    /**
     * Asserts and waits for the specified text to be visible on the page.
     *
     * @param text The text to wait for and assert visibility.
     */
    public void OT_assertAndWaitForTextVisible(String text, Integer... index) {
        Allure.step("Asserting and waiting for text \"" + text + "\" to be visible on the page", () -> {
            loadingCheck();
            Locator locator = page.locator("text=" + text);
            if (index.length > 0) {
                locator.nth(index[0]).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            } else {
                locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            }
        });
    }



    public void  OT_selectMultipleItemsByLocator(String locatorName, String[] answers, Integer... index) {
        HashMap<String, String> locatorValue = locatorMap(locatorName);

        Allure.step("Click on the page " + locatorValue.get("pages") +
                " and performing clicks on " + locatorName +
                " (" + locatorValue.get("locator") + ") and selected multiple value " + Arrays.toString(answers), () -> {

            loadingCheck();
            Locator locator = page.locator(locatorValue.get("locator"));

            if (answers != null && answers.length > 0) {
                for (String answer : answers) {
                    locator.click();
                    page.getByText(answer).nth(answer.indexOf(answer)).click();
                }
            } else {
                locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            }
        });
    }



    public void OT_fillByDynamicLocator(String locatorName, Float value, Integer indexNo, Integer... index) throws InterruptedException {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        String dynamicLocator = locatorValue.get("locator").replace("{dynamic}", String.valueOf(indexNo));

        Allure.step("Get locator from" + locatorValue.get("pages") + "and convert into dynamic locator" + locatorName + "(" + dynamicLocator + ")", () -> {
            loadingCheck();
            Locator locator = page.locator(dynamicLocator);
            locator.clear();
            locator.fill(String.format("%.2f", value));
            locator.evaluate("el => el.dispatchEvent(new Event('input', { bubbles: true }))");

        });
    }

    public void OT_fillByDynamicLocator(String locatorName, String dynamicValue, String value, Integer... index) throws InterruptedException {
        HashMap<String, String> locatorValue = locatorMap(locatorName);
        String dynamicLocator = locatorValue.get("locator").replace("{dynamic}", dynamicValue);
        Allure.step("Get locator from" + locatorValue.get("pages") + "and convert into dynamic locator" + locatorName + "(" + dynamicLocator + ")", () -> {
            loadingCheck();
            Locator locator = page.locator(dynamicLocator);
            locator.clear();
            locator.fill(value);
            locator.evaluate("el => el.dispatchEvent(new Event('input', { bubbles: true }))");
        });
    }
//    public String OT_getOptionValue(String locatorName, Integer... index) {
//        return Allure.step("Getting plan value for " + locatorName, () -> {
//            loadingCheck();
//            int optionIndex = (index.length > 0) ? index[0] : 0; // default to 0 if no index passed
//            String testValue = page.locator("#ratePlan > option").nth(optionIndex).getAttribute("value");
//            return testValue;
//        });
//    }

    public String OT_getOptionValue(String locatorName, Integer... index) {
        return Allure.step("Getting option value for " + locatorName, () -> {
            loadingCheck();
            int optionIndex = (index.length > 0) ? index[0] : 0; // default to 0 if no index passed
            String testValue = page.locator(locatorName).nth(optionIndex).getAttribute("value");
            return testValue;
        });
    }

    public void OT_selectDropdownByVisibleText(String selectLocator, String visibleText) {
        Allure.step("Selecting '" + visibleText + "' from dropdown " + selectLocator, () -> {
            loadingCheck();
            page.locator(selectLocator).selectOption(new SelectOption().setLabel(visibleText));
        });
    }
}
