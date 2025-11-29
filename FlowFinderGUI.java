package FlowFinder;

import javax.lang.model.element.Element;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class FlowFinderGUI {

	 public static void main(String[] args) {
		 List<String> allPostLinks = new ArrayList<>();
		 int page = 1;

		 while (true) {
			    String archiveUrl = "https://www.poudrerockreport.com/page/" + page + "/";
			    System.out.println("Connecting to archive: " + archiveUrl);

			    try {
			        Document doc = Jsoup.connect(archiveUrl)
			                .userAgent("Mozilla/5.0")
			                .timeout(10000) // optional but helpful
			                .get();

			        Elements postLinks = doc.select("h2.entry-title > a");

			        if (postLinks.isEmpty()) {
			            System.out.println("No more posts found at page " + page);
			            break;
			        }

			        for (org.jsoup.nodes.Element link : postLinks) {
			            allPostLinks.add(link.attr("href"));
			        }

			        page++;
			        Thread.sleep(500);

			    } catch (org.jsoup.HttpStatusException httpEx) {
			        if (httpEx.getStatusCode() == 404) {
			            System.out.println("✅ Reached end of archive at page " + page + " (404).");
			            break;
			        } else {
			            System.out.println("⚠️ HTTP error at page " + page + ": " + httpEx.getStatusCode());
			            page++; // try next page anyway
			        }
			    } catch (Exception e) {
			        System.out.println("⚠️ Unexpected error on page " + page + ": " + e.getMessage());
			        page++; // try next page anyway
			    }
			}


	        System.out.println("\n✅ Total posts collected: " + allPostLinks.size());

	        // 🧪 Step 2: Scrape each post for flow data
	        try (BufferedWriter writer = new BufferedWriter(new FileWriter("river_flow_data2.csv"))) {
	            writer.write("Date,Title,Location,Stage (ft),Flow (cfs),Air Temp,Water Temp\n");

	            for (String url : allPostLinks) {
	                try {
	                    Document doc = Jsoup.connect(url)
	                            .userAgent("Mozilla/5.0")
	                            .get();

	                    org.jsoup.nodes. Element content = doc.selectFirst("div.entry-content");
	                    if (content == null) continue;

	                    String fullText = content.text();
	                    String title = doc.selectFirst("h1.entry-title").text().replace(",", "");
	                    String date = extractDateFromText(fullText);

	                    String airTemp = extractWeatherInfo(fullText, "Air Temp in Poudre Park: Actual ([\\d]+)");
	                    String waterTemp = extractWeatherInfo(fullText, "Water Temp Poudre Park: Approx ([\\d]+)");

	                    // Flow data regex
	                    Pattern pattern = Pattern.compile(
	                            "(Poudre at .*?|Narrows|Hewlett Gulch Bridge|Mouth of the Canyon):.*?Stage: ([\\d.]+) Feet; Flow: ([\\d.]+)",
	                            Pattern.CASE_INSENSITIVE);

	                    Matcher matcher = pattern.matcher(fullText);
	                    while (matcher.find()) {
	                        String location = matcher.group(1).trim();
	                        String stage = matcher.group(2);
	                        String flow = matcher.group(3);

	                        writer.write(String.format("%s,%s,%s,%s,%s,%s,%s\n",
	                                date, title, location, stage, flow, airTemp, waterTemp));
	                        writer.flush();
	                    }

	                    // Delay between each post (1–2 seconds)
	                    Thread.sleep(1000 + (int)(Math.random() * 1000));

	                } catch (Exception e) {
	                    System.out.println("Failed to process post: " + url);
	                    e.printStackTrace();
	                }
	            }

	            System.out.println("✅ Data written to river_flow_data.csv");

	        } catch (IOException e) {
	            System.out.println("Failed to write CSV:");
	            e.printStackTrace();
	        }
	        finally {
	            System.out.println("✅ Program complete. Check river_flow_data.csv for output.");
	        }
	    }

	    private static String extractDateFromText(String text) {
	        Pattern datePattern = Pattern.compile("([A-Z][a-z]+ \\d{1,2}, \\d{4})");
	        Matcher matcher = datePattern.matcher(text);
	        return matcher.find() ? matcher.group(1) : "Unknown";
	    }

	    private static String extractWeatherInfo(String text, String regex) {
	        Pattern pattern = Pattern.compile(regex);
	        Matcher matcher = pattern.matcher(text);
	        return matcher.find() ? matcher.group(1) : "N/A";
	    }
	}



