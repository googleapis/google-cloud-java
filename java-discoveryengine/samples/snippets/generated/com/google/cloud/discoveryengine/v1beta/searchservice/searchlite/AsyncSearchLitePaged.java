/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.discoveryengine.v1beta.samples;

// [START discoveryengine_v1beta_generated_SearchService_SearchLite_Paged_async]
import com.google.cloud.discoveryengine.v1beta.BranchName;
import com.google.cloud.discoveryengine.v1beta.SearchRequest;
import com.google.cloud.discoveryengine.v1beta.SearchResponse;
import com.google.cloud.discoveryengine.v1beta.SearchServiceClient;
import com.google.cloud.discoveryengine.v1beta.ServingConfigName;
import com.google.cloud.discoveryengine.v1beta.SessionName;
import com.google.cloud.discoveryengine.v1beta.UserInfo;
import com.google.common.base.Strings;
import com.google.protobuf.Value;
import java.util.ArrayList;
import java.util.HashMap;

public class AsyncSearchLitePaged {

  public static void main(String[] args) throws Exception {
    asyncSearchLitePaged();
  }

  public static void asyncSearchLitePaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SearchServiceClient searchServiceClient = SearchServiceClient.create()) {
      SearchRequest request =
          SearchRequest.newBuilder()
              .setServingConfig(
                  ServingConfigName.ofProjectLocationDataStoreServingConfigName(
                          "[PROJECT]", "[LOCATION]", "[DATA_STORE]", "[SERVING_CONFIG]")
                      .toString())
              .setBranch(
                  BranchName.ofProjectLocationDataStoreBranchName(
                          "[PROJECT]", "[LOCATION]", "[DATA_STORE]", "[BRANCH]")
                      .toString())
              .setQuery("query107944136")
              .addAllPageCategories(new ArrayList<String>())
              .setImageQuery(SearchRequest.ImageQuery.newBuilder().build())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setOffset(-1019779949)
              .setOneBoxPageSize(1988477988)
              .addAllDataStoreSpecs(new ArrayList<SearchRequest.DataStoreSpec>())
              .setNumResultsPerDataStore(397658288)
              .setFilter("filter-1274492040")
              .setCanonicalFilter("canonicalFilter-722283124")
              .setOrderBy("orderBy-1207110587")
              .setUserInfo(UserInfo.newBuilder().build())
              .setLanguageCode("languageCode-2092349083")
              .setRegionCode("regionCode-1991004415")
              .addAllFacetSpecs(new ArrayList<SearchRequest.FacetSpec>())
              .setBoostSpec(SearchRequest.BoostSpec.newBuilder().build())
              .putAllParams(new HashMap<String, Value>())
              .setQueryExpansionSpec(SearchRequest.QueryExpansionSpec.newBuilder().build())
              .setSpellCorrectionSpec(SearchRequest.SpellCorrectionSpec.newBuilder().build())
              .setUserPseudoId("userPseudoId-1155274652")
              .setContentSearchSpec(SearchRequest.ContentSearchSpec.newBuilder().build())
              .setEmbeddingSpec(SearchRequest.EmbeddingSpec.newBuilder().build())
              .setRankingExpression("rankingExpression2110320494")
              .setSafeSearch(true)
              .putAllUserLabels(new HashMap<String, String>())
              .setNaturalLanguageQueryUnderstandingSpec(
                  SearchRequest.NaturalLanguageQueryUnderstandingSpec.newBuilder().build())
              .setSearchAsYouTypeSpec(SearchRequest.SearchAsYouTypeSpec.newBuilder().build())
              .setDisplaySpec(SearchRequest.DisplaySpec.newBuilder().build())
              .addAllCrowdingSpecs(new ArrayList<SearchRequest.CrowdingSpec>())
              .setSession(
                  SessionName.ofProjectLocationDataStoreSessionName(
                          "[PROJECT]", "[LOCATION]", "[DATA_STORE]", "[SESSION]")
                      .toString())
              .setSessionSpec(SearchRequest.SessionSpec.newBuilder().build())
              .setRelevanceFilterSpec(SearchRequest.RelevanceFilterSpec.newBuilder().build())
              .setPersonalizationSpec(SearchRequest.PersonalizationSpec.newBuilder().build())
              .setRelevanceScoreSpec(SearchRequest.RelevanceScoreSpec.newBuilder().build())
              .setSearchAddonSpec(SearchRequest.SearchAddonSpec.newBuilder().build())
              .setCustomRankingParams(SearchRequest.CustomRankingParams.newBuilder().build())
              .setEntity("entity-1298275357")
              .build();
      while (true) {
        SearchResponse response = searchServiceClient.searchLiteCallable().call(request);
        for (SearchResponse.SearchResult element : response.getResultsList()) {
          // doThingsWith(element);
        }
        String nextPageToken = response.getNextPageToken();
        if (!Strings.isNullOrEmpty(nextPageToken)) {
          request = request.toBuilder().setPageToken(nextPageToken).build();
        } else {
          break;
        }
      }
    }
  }
}
// [END discoveryengine_v1beta_generated_SearchService_SearchLite_Paged_async]
