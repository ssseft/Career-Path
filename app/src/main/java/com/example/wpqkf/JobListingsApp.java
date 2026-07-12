package com.example.wpqkf;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Scanner;

public class JobListingsApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter keywords: ");
        String keywords = scanner.nextLine();

        System.out.print("Enter job mid code: ");
        String jobMidCd = scanner.nextLine();

        System.out.print("Enter bbs gb: ");
        String bbsGb = scanner.nextLine();

        System.out.print("Enter education level (comma-separated): ");
        String eduLv = scanner.nextLine();

        fetchJobListings(keywords, jobMidCd, bbsGb, eduLv);
    }

    public static void fetchJobListings(String keywords, String jobMidCd, String bbsGb, String eduLv) {
        String apiUrl = "https://oapi.saramin.co.kr/job-search";
        String accessKey = "GscmnVN0Bnn5qwa2NtSd3OYUwqrc3JV2ImTsLfuEFBknby9DXRgy6";
        int start = 1;
        int count = 10;

        try {
            URL url = new URL(apiUrl + "?access-key=" + accessKey +
                    "&keywords=" + keywords +
                    "&job_mid_cd=" + jobMidCd +
                    "&bbs_gb=" + bbsGb +
                    "&edu_lv=" + eduLv +
                    "&start=" + start +
                    "&count=" + count);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String line;
                StringBuilder response = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                System.out.println("Response: " + response.toString());
            } else {
                System.out.println("Failed to fetch job listings. Response code: " + responseCode);
            }
        } catch (IOException e) {
            System.out.println("An exception occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}