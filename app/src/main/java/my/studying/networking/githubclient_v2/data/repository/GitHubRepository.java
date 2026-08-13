package my.studying.networking.githubclient_v2.data.repository;

import androidx.annotation.NonNull;
import java.util.List;
import my.studying.networking.githubclient_v2.data.api.GitHubApiService;
import my.studying.networking.githubclient_v2.data.api.RetrofitClient;
import my.studying.networking.githubclient_v2.data.model.Repository;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GitHubRepository {

    private final GitHubApiService apiService;

    public GitHubRepository() {
        this(RetrofitClient.getApiService());
    }

    public GitHubRepository(GitHubApiService apiService) {
        this.apiService = apiService;
    }

    public void listOrgRepos(String org, RepoCallback<List<Repository>> callback) {
        apiService.listOrgRepos(org).enqueue(new Callback<List<Repository>>() {
            @Override
            public void onResponse(@NonNull Call<List<Repository>> call, @NonNull Response<List<Repository>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch repositories or repository list is empty");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Repository>> call, @NonNull Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Network failure");
            }
        });
    }

    public void getRepoDetails(String org, String repo, RepoCallback<Repository> callback) {
        apiService.getRepo(org, repo).enqueue(new Callback<Repository>() {
            @Override
            public void onResponse(@NonNull Call<Repository> call, @NonNull Response<Repository> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch repository details");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Repository> call, @NonNull Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Network failure");
            }
        });
    }
}
