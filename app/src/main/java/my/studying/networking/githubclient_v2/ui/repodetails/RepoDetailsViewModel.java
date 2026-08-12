package my.studying.networking.githubclient_v2.ui.repodetails;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoDetailsViewModel extends ViewModel {
    private final GitHubRepository repository;
    private final MutableLiveData<Resource<Repository>> repoDetails = new MutableLiveData<>();

    public RepoDetailsViewModel() {
        this.repository = new GitHubRepository();
    }

    public RepoDetailsViewModel(GitHubRepository repository) {
        this.repository = repository;
    }

    public LiveData<Resource<Repository>> getRepoDetails() {
        return repoDetails;
    }

    public void loadRepoDetails(String org, String repo) {
        if (org == null || repo == null) {
            repoDetails.setValue(Resource.error("Invalid args", null));
            return;
        }
        repoDetails.setValue(Resource.loading(null));
        repository.getRepoDetails(org, repo, new RepoCallback<Repository>() {
            @Override
            public void onSuccess(Repository result) {
                repoDetails.setValue(Resource.success(result));
            }

            @Override
            public void onError(Throwable throwable) {
                repoDetails.setValue(Resource.error("Failed to load details", null));
            }
        });
    }
}
