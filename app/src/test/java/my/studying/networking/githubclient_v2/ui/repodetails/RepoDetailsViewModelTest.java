package my.studying.networking.githubclient_v2.ui.repodetails;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoDetailsViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private TestGitHubRepository repository;
    private RepoDetailsViewModel viewModel;

    @Before
    public void setUp() {
        repository = new TestGitHubRepository();
        viewModel = new RepoDetailsViewModel(repository);
    }

    @Test
    public void loadRepoDetails_nullOrg_returnsError() {
        viewModel.loadRepoDetails(null, "repo");

        Resource<Repository> result = viewModel.getRepoDetails().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.status);
        assertEquals("Invalid args", result.message);
    }

    @Test
    public void loadRepoDetails_nullRepo_returnsError() {
        viewModel.loadRepoDetails("org", null);

        Resource<Repository> result = viewModel.getRepoDetails().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.status);
        assertEquals("Invalid args", result.message);
    }

    @Test
    public void loadRepoDetails_success_returnsSuccessWithData() {
        repository.shouldReturnError = false;
        repository.fakeRepo = new Repository();

        viewModel.loadRepoDetails("org", "repo");

        Resource<Repository> result = viewModel.getRepoDetails().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.SUCCESS, result.status);
        assertNotNull(result.data);
    }

    @Test
    public void loadRepoDetails_failure_returnsError() {
        repository.shouldReturnError = true;

        viewModel.loadRepoDetails("org", "repo");

        Resource<Repository> result = viewModel.getRepoDetails().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.status);
        assertEquals("Failed to load details", result.message);
    }

    private static class TestGitHubRepository extends GitHubRepository {
        boolean shouldReturnError = false;
        Repository fakeRepo = null;

        public TestGitHubRepository() {
            super(null);
        }

        @Override
        public void getRepoDetails(String org, String repo, RepoCallback<Repository> callback) {
            if (shouldReturnError) {
                callback.onError(new Exception("Network error"));
            } else {
                callback.onSuccess(fakeRepo);
            }
        }
    }
}
