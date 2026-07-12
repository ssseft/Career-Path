package com.example.wpqkf;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

import android.app.AlertDialog;

public class Fragment3 extends Fragment {

    private ListView mAPIListView;
    private ArrayAdapter<String> mAdapter;
    private ArrayList<String> mJobList;
    private String selectedLocationCode = "";
    private int startgo = 1;


    HashMap<String, String> locationCodeMap = new HashMap<>();

    String[] locations = {
            "서울전체", "강남구", "강동구", "강북구", "강서구", "관악구", "광진구", "구로구", "금천구", "노원구", "도봉구",
            "동대문구", "동작구", "마포구", "서대문구", "서초구", "성동구", "성북구", "송파구", "양천구", "영등포구", "용산구",
            "은평구", "종로구", "중구", "중랑구", "경기전체", "가평군", "고양시", "고양시 덕양구", "고양시 일산동구",
            "고양시 일산서구", "과천시", "광명시", "광주시", "구리시", "군포시", "김포시", "남양주시", "동두천시", "부천시",
            "부천시 소사구", "부천시 오정구", "부천시 원미구", "성남시", "성남시 분당구", "성남시 수정구", "성남시 중원구",
            "수원시", "수원시 권선구", "수원시 영통구", "수원시 장안구", "수원시 팔달구", "시흥시", "안산시", "안산시 단원구",
            "안산시 상록구", "안성시", "안양시", "안양시 동안구", "안양시 만안구", "양주시", "양평군", "여주시", "연천군",
            "오산시", "용인시", "용인시 기흥구", "용인시 수지구", "용인시 처인구", "의왕시", "의정부시", "이천시", "파주시",
            "평택시", "포천시", "하남시", "화성시", "광주전체", "광산구", "남구", "동구", "북구", "서구", "대구전체", "남구",
            "달서구", "달성군", "동구", "북구", "서구", "수성구", "중구", "군위군", "대전전체", "대덕구", "동구", "서구", "유성구",
            "중구", "부산전체", "강서구", "금정구", "기장군", "남구", "동구", "동래구", "부산진구", "북구", "사상구", "사하구",
            "서구", "수영구", "연제구", "영도구", "중구", "해운대구", "울산전체", "남구", "동구", "북구", "울주군", "중구",
            "인천전체", "강화군", "계양구", "미추홀구", "남동구", "동구", "부평구", "서구", "연수구", "옹진군", "중구",
            "강원전체", "강릉시", "고성군", "동해시", "삼척시", "속초시","양구군", "양양군", "영월군", "원주시", "인제군", "정선군", "철원군",
            "춘천시", "태백시", "평창군", "홍천군", "화천군", "횡성군", "경남전체", "거제시", "거창군",
            "고성군", "김해시", "남해군", "창원시 마산회원구", "창원시 마산합포구", "창원시 성산구",
            "창원시 의창구", "밀양시", "사천시", "산청군", "양산시", "의령군", "진주시", "창원시 진해구",
            "창녕군", "창원시", "통영시", "하동군", "함안군", "함양군", "합천군", "경북전체", "경산시",
            "경주시", "고령군", "구미시", "군위군", "김천시", "문경시", "봉화군", "상주시", "성주군",
            "안동시", "영덕군", "영양군", "영주시", "영천시", "예천군", "울릉군", "울진군", "의성군",
            "청도군", "청송군", "칠곡군", "포항시", "포항시 남구", "포항시 북구", "전남전체", "강진군",
            "고흥군", "곡성군", "광양시", "구례군", "나주시", "담양군", "목포시", "무안군", "보성군",
            "순천시", "신안군", "여수시", "영광군", "영암군", "완도군", "장성군", "장흥군", "진도군",
            "함평군", "해남군", "화순군", "전북전체", "고창군", "군산시", "김제시", "남원시", "무주군",
            "부안군", "순창군", "완주군", "익산시", "임실군", "장수군", "전주시", "전주시 덕진구",
            "전주시 완산구", "정읍시", "진안군", "충북전체", "괴산군", "단양군", "보은군", "영동군",
            "옥천군", "음성군", "제천시", "증평군", "진천군", "청원군", "청주시", "청주시 상당구",
            "청주시 흥덕구", "충주시", "청주시 청원구", "청주시 서원구", "충남전체", "계룡시", "공주시",
            "금산군", "논산시", "당진시", "보령시", "부여군", "서산시", "서천군", "아산시", "연기군", "예산군", "천안시",
            "천안시 동남구", "천안시 서북구", "청양군", "태안군", "홍성군", "제주전체",
            "서귀포시", "제주시", "전국"
    };

    String[] codes = {
            "101000", "101010", "101020", "101030", "101040", "101050", "101060", "101070",
            "101080", "101090", "101100", "101110", "101120", "101130", "101140", "101150",
            "101160", "101170", "101180", "101190", "101200", "101210", "101220", "101230",
            "101240", "101250", "102000", "102010", "102020", "102030", "102040", "102050",
            "102060", "102070", "102080", "102090", "102100", "102110", "102120", "102130",
            "102140", "102150", "102160", "102170", "102180", "102190", "102200", "102210",
            "102220", "102230", "102240", "102250", "102260", "102270", "102280", "102290",
            "102300", "102310", "102320", "102330", "102340", "102350", "102360", "102370",
            "102380", "102390", "102400", "102410", "102420", "102430", "102440", "102450",
            "102460", "102470", "102480", "102490", "102500", "102510", "103000", "103010",
            "103020", "103030", "103040", "103050", "104000", "104010", "104020", "104030",
            "104040", "104050", "104060", "104070", "104080", "104090", "105000", "105010",
            "105020", "105030", "105040", "105050", "106000", "106010", "106020", "106030",
            "106040", "106050", "106060", "106070", "106080", "106090", "106100", "106110",
            "106120", "106130", "106140", "106150", "106160", "107000", "107010", "107020",
            "107030", "107040", "107050", "108000", "108010", "108020", "108030", "108040",
            "108050", "108060", "108070", "108080", "108090", "108100", "109000", "109010",
            "109020", "109030", "109040", "109050", "109060", "109070", "109080", "109090",
            "109100", "109110", "109120", "109130", "109140", "109150", "109160", "109170",
            "109180", "110000", "110010", "110020", "110030", "110040", "110050", "110053",
            "110055", "110057", "110059", "110070", "110080", "110090", "110100", "110110",
            "110120", "110130", "110140", "110150", "110160", "110170", "110180", "110190",
            "110200", "111000", "111010", "111020", "111030", "111040", "111050", "111060",
            "111070", "111080", "111090", "111100", "111110", "111120", "111130", "111140",
            "111150", "111160", "111170", "111180", "111190", "111200", "111210", "111220",
            "111230", "111240", "111250", "112000", "112010", "112020", "112030", "112040",
            "112050", "112060", "112070", "112080", "112090", "112100", "112110", "112120",
            "112130", "112140", "112150", "112160", "112170", "112180",
            "112190", "112200", "112210", "112220", "113000", "113010", "113020", "113030",
            "113040", "113050", "113060", "113070", "113080", "113090", "113100", "113110",
            "113120", "113130", "113140", "113150", "113160", "114000", "114010", "114020",
            "114030", "114040", "114050", "114060", "114070", "114080", "114090", "114100",
            "114110", "114120", "114130", "114140", "114150", "114160", "115000", "115010",
            "115020", "115030", "115040", "115050", "115060", "115070", "115080", "115090",
            "115100", "115110", "115120", "115130", "115133", "115135", "115140", "115150",
            "115160", "116000", "116030", "116040", "117000"
    };

    public Fragment3() {
        for (int i = 0; i < locations.length; i++) {
            locationCodeMap.put(locations[i], codes[i]);
        }
    }



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fag3, container, false);

        mAPIListView = rootView.findViewById(R.id.APIListView);
        mJobList = new ArrayList<>();
        mAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, mJobList);
        mAPIListView.setAdapter(mAdapter);

        rootView.findViewById(R.id.previousButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (startgo <= 1) {
                    // Prevent startgo from falling below 1
                    return;
                }
                startgo--; // 이전 버튼을 누를 때 startgo 값을 1 감소
                String keyword = ((EditText) rootView.findViewById(R.id.keywordsText)).getText().toString();
                if (keyword.isEmpty()) {
                    keyword = ""; // 아무것도 입력하지 않았을 때
                }
                new FetchJobTask().execute(keyword, selectedLocationCode);
            }
        });

        rootView.findViewById(R.id.nextButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startgo++; // 다음 버튼을 누를 때 startgo 값을 1 증가
                String keyword = ((EditText) rootView.findViewById(R.id.keywordsText)).getText().toString();
                if (keyword.isEmpty()) {
                    keyword = ""; // 아무것도 입력하지 않았을 때
                }
                new FetchJobTask().execute(keyword, selectedLocationCode);
            }
        });

        rootView.findViewById(R.id.kwsendButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String keyword = ((EditText) rootView.findViewById(R.id.keywordsText)).getText().toString();
                if (!keyword.isEmpty()) {
                    new FetchJobTask().execute(keyword, selectedLocationCode);
                } else {
                    keyword = ""; // Set keyword to ""
                    new FetchJobTask().execute(keyword, selectedLocationCode);
                }
            }
        });

        rootView.findViewById(R.id.areaButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAlertDialog();
            }
        });

        mAPIListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String jobInfo = mJobList.get(position);
                String[] lines = jobInfo.split("\n");
                String url = null;
                for (String line : lines) {
                    if (line.startsWith("URL: ")) {
                        url = line.substring(5);
                        break;
                    }
                }
                if (url != null) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                } else {
                    Toast.makeText(getContext(), "URL not found", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return rootView;
    }

    private void showAlertDialog() {
        final ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(requireContext(), R.layout.view_checked_areaview, locations);

        AlertDialog.Builder ad = new AlertDialog.Builder(requireContext());
        ad.setTitle("Select Location");
        ad.setSingleChoiceItems(adapter, -1, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                CheckedTextView checkedTv = (CheckedTextView) adapter.getView(which, null, null);
                checkedTv.setChecked(true);

                selectedLocationCode = locationCodeMap.get(locations[which]);

                Toast.makeText(requireContext(), locations[which], Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                    }
                }, 500L);
            }
        });

        ad.create().show();
    }


    private class FetchJobTask extends AsyncTask<String, Void, ArrayList<String>> {

        @Override
        protected ArrayList<String> doInBackground(String... params) {
            String keyword = params[0];
            String locationCode = params[1];
            ArrayList<String> jobList = new ArrayList<>();

            String apiUrl = "https://oapi.saramin.co.kr/job-search";
            String apiKey = "Z8ifcpbWy99B6n3IujIhDSO9LwdDrk61MZOXlbtboBsionA7exF";

            String urlParams = "access-key=" + apiKey +
                    "&job_type=1,2,4,9,10,11" +
                    "&edu_lv=3,8" +
                    "&ind_cd=3" +
                    "&job_mid_cd=2" +
                    "&start=" + startgo + // start 대신에 startgo 변수 사용
                    "&sr=directhire" + // Added "&" before "sr"
                    "&count=5" +
                    "&keywords=" + keyword +
                    "&loc_cd=" + locationCode;

            String fullUrl = apiUrl + "?" + urlParams;

            try {
                URL url = new URL(fullUrl);
                HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                InputStream inputStream = urlConnection.getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder stringBuilder = new StringBuilder();
                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    stringBuilder.append(line);
                }
                bufferedReader.close();
                String responseJson = stringBuilder.toString();

                JSONObject jsonResponse = new JSONObject(responseJson);
                JSONArray jobsArray = jsonResponse.getJSONObject("jobs").getJSONArray("job");
                for (int i = 0; i < jobsArray.length(); i++) {
                    JSONObject jobObject = jobsArray.getJSONObject(i);
                    String companyName = jobObject.getJSONObject("company").getJSONObject("detail").getString("name");
                    String recruitmentNotice = jobObject.getJSONObject("position").getString("title");
                    String jobUrl = jobObject.getString("url");

                    JSONObject jobCodeObject = jobObject.getJSONObject("position").getJSONObject("job-code");
                    String jobCode = jobCodeObject.getString("name");

                    JSONObject jobTypeObject = jobObject.getJSONObject("position").getJSONObject("job-type");
                    String workType = jobTypeObject.getString("name");

                    String region = jobObject.getJSONObject("position").getJSONObject("location").getString("name").replace("&gt;", ">");

                    String jobInfo = "기업: " + companyName + "\n" +
                            "채용 정보: " + recruitmentNotice + "\n" +
                            "근무 유형: " + workType + "\n" +
                            "직업 키워드: " + jobCode + "\n" +
                            "지역: " + region + "\n" +
                            "URL: " + jobUrl + "\n";
                    jobList.add(jobInfo);
                }
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }

            return jobList;
        }

        @Override
        protected void onPostExecute(ArrayList<String> jobList) {
            super.onPostExecute(jobList);

            mJobList.clear();
            mJobList.addAll(jobList);
            mAdapter.notifyDataSetChanged();
        }
    }
}