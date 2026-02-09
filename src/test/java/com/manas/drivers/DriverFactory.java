package com.manas.drivers;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;

public class DriverFactory {
    private static final ThreadLocal<WebDriver> TL = new ThreadLocal<>();

    public static WebDriver getDriver(){
        return TL.get();
    }

    public static void createDriver() throws Exception {
        String runOn = System.getProperty("runOn", "bs");
        String headless = System.getProperty("headless", "false");

        //Local Execution
        if (runOn.equalsIgnoreCase("local")){
            ChromeOptions options = new ChromeOptions();
            if(headless.equalsIgnoreCase("true")){
                options.addArguments("--headless=new");
            }
            options.addArguments("--window-size=1400,900");
            TL.set(new ChromeDriver(options));
            return;
        }

        //Browserstack Execution
        if (runOn.equalsIgnoreCase("bs")){
            String username = System.getenv("BROWSERSTACK_USERNAME");
            String accessKey = System.getenv("BROWSERSTACK_ACCESS_KEY");

            MutableCapabilities caps = new MutableCapabilities();

            TL.set(new RemoteWebDriver(
                    new URL("https://" + username + ":" + accessKey + "@hub.browserstack.com/wd/hub"),
                    caps
            ));
        }
    }

    public static void quitDriver(){
        if (TL.get() != null){
            TL.get().quit();
            TL.remove();
        }
    }
}
