package automation;


	import java.time.Duration;
	import java.util.List;
	import java.util.Scanner;

	import org.openqa.selenium.By;
	import org.openqa.selenium.TimeoutException;
	import org.openqa.selenium.WebDriver;
	import org.openqa.selenium.WebElement;
	import org.openqa.selenium.chrome.ChromeDriver;
	import org.openqa.selenium.edge.EdgeDriver;
	import org.openqa.selenium.support.ui.ExpectedConditions;
	import org.openqa.selenium.support.ui.Select;
	import org.openqa.selenium.support.ui.WebDriverWait;

	public class MiniProjectEBay {
	    private WebDriver driver;

	    private static final String baseUrl = "https://www.ebay.com/";

	    // #OPTIONAL GETTER IF NEEDED OUTSIDE CLASS
	    public WebDriver getDriver() {
	        return driver;
	    }

	 // #LAUNCH BROWSER AND OPEN URL
	 public WebDriver createDriver(String browser) {
      if (browser == null || browser.trim().isEmpty()) browser = "Chrome";

	   switch (browser.trim().toLowerCase()) {
	            case "chrome":
	                driver = new ChromeDriver();
	                break;
	            case "edge":
	                driver = new EdgeDriver();
	                break;
	            default:
throw new IllegalArgumentException("Unsupported browser: " + browser + " | Use: chrome or edge");
	        }
	        driver.manage().window().maximize();
	        driver.navigate().to(baseUrl);
	        System.out.println("[INFO] Opened: " + baseUrl);
	        return driver;
	    }

	    // #EXPLICIT WAIT HELPERS
	    private WebDriverWait getwait() {
	        return new WebDriverWait(driver, Duration.ofSeconds(12));
	    }

	    private void click(By locator) {
	        getwait().until(ExpectedConditions.elementToBeClickable(locator)).click();
	    }

	    private WebElement visible(By locator) {
	        return getwait().until(ExpectedConditions.visibilityOfElementLocated(locator));
	    }

	    // #STEP: Open Advanced search from home
	    public void openAdvanced() {
	        // Advanced link near the search bar 
	        By advancedLink = By.xpath("//*[@id='gh-f']/div[2]/a");
	        try {
	            click(advancedLink);
	            // Verify advanced form is visible
	            
	            By keywordsInput = By.id("_nkw");
	            visible(keywordsInput);
	            System.out.println("[PASS] Advanced search page opened.");
	        } catch (TimeoutException te) {
	            System.out.println("[FAIL] Could not open Advanced search.");
	        }
	    }

	    // #STEP: Enter keywords and choose keyword option
	    public void enterKeywordsAndOption(String keywords, String keywordOptionVisibleText) {
	        By keywordsInput = By.id("_nkw"); // main keywords input
	        // The keyword options dropDown on advanced page often maps to name/select for "in_kw" like _in_kw or similar
	        // We'll try a reSilient locator by id if present; fallback by name
	        By keywordOptions = By.cssSelector("select[id*='_in_kw'], select[name*='_in_kw']");

	        try {
	            WebElement input = visible(keywordsInput);
	            input.clear();
	            input.sendKeys(keywords);
	            System.out.println("[INFO] Entered keywords: " + keywords);

	            WebElement optionsSelectEl = visible(keywordOptions);
	            new Select(optionsSelectEl).selectByVisibleText(keywordOptionVisibleText);
	            System.out.println("[INFO] Selected keyword option: " + keywordOptionVisibleText);
	        } catch (TimeoutException te) {
	            System.out.println("[FAIL] Could not set keywords or keyword option.");
	        }
	    }

	    // #STEP: Select Category
	    public void selectCategory(String visibleText) {
	        // Category dropDown on advanced button
	        By categorySelect = By.xpath("//*[@id='s0-1-20-4[0]-7[3]-_sacat']");
	        try {
	            WebElement sel = visible(categorySelect);
	            new Select(sel).selectByVisibleText(visibleText);
	            System.out.println("[PASS] Selected category: " + visibleText);
	        } catch (TimeoutException te) {
	            System.out.println("[FAIL] Could not select category: " + visibleText);
	        }
	    }

	    // #STEP: Toggle filters (examples similar to your basic code intent)
	    public void setFilters() {
	        // NOTE: These controls can vary. We try representative, resilient locators:

	        // 1) Search title and description (Title & description)
	        // Often checkBox has id LH_TitleDesc on advanced page as well
	        By titleDesc = By.xpath("//div[2]//fieldset[2]/div[1]/label");
	        try {
	            WebElement cb = visible(titleDesc);
	            if (!cb.isSelected()) cb.click();
	            System.out.println("[INFO] Enabled 'Search in title and description'.");
	        } catch (TimeoutException ignored) {
	            System.out.println("[WARN] 'Title & description' checkbox not found (skipping).");
	        }

	        // 2) Condition block — expand if needed and choose any condition (e.g., New)
	        // Advanced page usually has condition checkBoxes like LH_BIN, LH_ItemCondition etc.
	        // We’ll look for a 'New' condition by label text to keep it simple:
	        By newConditionLabel = By.xpath("//label[normalize-space()='New' or contains(.,'New')]");
	        try {
	            WebElement label = visible(newConditionLabel);
	            label.click();
	            System.out.println("[INFO] Selected condition: New");
	        } catch (TimeoutException ignored) {
	            System.out.println("[WARN] Condition 'New' not found (skipping).");
	        }

	        // 4) Selecting Location as "Worldwide"
	        By worldwide = By.xpath("//label[normalize-space()='Worldwide' or contains(.,'Worldwide')]");
	        try {
	            WebElement label = visible(worldwide);
	            label.click();
	            System.out.println("[INFO] Selected location: Worldwide");
	        } catch (TimeoutException ignored) {
	            System.out.println("[WARN] Location option not found (skipping).");
	        }
	    }

	    // #STEP: Submit Search
	    public void submitSearch() {
	        // By Clicking Advanced form’s submit button 
	        By submitBtn = By.xpath("/html/body/div[2]/div/main/form/div[2]/button");
	        try {
	            click(submitBtn);
	            // Wait some result element is visible such as search result container
	            By resultsContainer = By.cssSelector("ul.srp-results, .srp-controls__control, .srp-main");
	            visible(resultsContainer);
	            System.out.println("[PASS] Search submitted and results page loaded.");
	        } catch (TimeoutException te) {
	            System.out.println("[FAIL] Could not submit search or load results.");
	        }
	    }

	    // #STEP: Extract all links on results page
	    public void dumpAllLinks() {
	        List<WebElement> links = driver.findElements(By.tagName("a"));
	        System.out.println("[INFO] Total anchors found: " + links.size());
	        for (WebElement link : links) {
	            String href = link.getAttribute("href");
	            if (href != null && !href.isBlank()) {
	                System.out.println(href);
	            }
	        }
	    }

	    // #CLOSE
	    public void close() {
	        if (driver != null) {
	            driver.quit();
	            driver = null;
	            System.out.println("[INFO] Browser closed successfully.");
	        }
	    }

	    // #MAIN: Main Method
	    public static void main(String[] args) {
	        MiniProjectEBay app = new MiniProjectEBay();

	        // take input from user
	        Scanner sc = new Scanner(System.in);
	        System.out.print("Enter browser name (Chrome/Edge): ");
	        String browser = sc.nextLine();
	        sc.close();

	        try {
	            app.createDriver(browser);

	            // Steps
	            app.openAdvanced();
	            app.enterKeywordsAndOption("outdoor toys", "Any words, any order");
	            app.selectCategory("Toys & Hobbies");
	            app.setFilters();
	            app.submitSearch();
	            app.dumpAllLinks();

	        } catch (Exception e) {
	            System.out.println("[ERROR] Unexpected error: " + e.getMessage());
	        } finally {
	            app.close();
	        }
	    }
	}
