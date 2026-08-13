package my.studying.networking.githubclient_v2.ui.repodetails;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import androidx.arch.core.executor.ArchTaskExecutor;
import androidx.arch.core.executor.TaskExecutor;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoDetailsViewModelTest {

    private FakeGitHubRepository fakeRepository;
    private RepoDetailsViewModel viewModel;

    static class FakeGitHubRepository extends GitHubRepository {
        String lastOrg;
        String lastRepo;
        RepoCallback<Repository> lastCallback;

        public FakeGitHubRepository() {
            super(null);
        }

        @Override
        public void getRepoDetails(String org, String repo, RepoCallback<Repository> callback) {
            this.lastOrg = org;
            this.lastRepo = repo;
            this.lastCallback = callback;
        }
    }

    @Before
    public void setUp() {
        ArchTaskExecutor.getInstance().setDelegate(new TaskExecutor() {
            @Override
            public void executeOnDiskIO(Runnable runnable) {
                runnable.run();
            }

            @Override
            public void postToMainThread(Runnable runnable) {
                runnable.run();
            }

            @Override
            public boolean isMainThread() {
                return true;
            }
        });
        fakeRepository = new FakeGitHubRepository();
        viewModel = new RepoDetailsViewModel(fakeRepository);
    }

    @After
    public void tearDown() {
        ArchTaskExecutor.getInstance().setDelegate(null);
    }

    @Test
    public void loadRepoDetails_invalidArgs_emitsErrorResource() {
        viewModel.loadRepoDetails(null, "repo");
        Resource<Repository> resource = viewModel.getRepoDetails().getValue();
        assertNotNull(resource);
        assertEquals(Resource.Status.ERROR, resource.status);

        viewModel.loadRepoDetails("org", null);
        resource = viewModel.getRepoDetails().getValue();
        assertNotNull(resource);
        assertEquals(Resource.Status.ERROR, resource.status);
    }

    @Test
    public void loadRepoDetails_success_emitsSuccessResource() {
        String org = "octocat";
        String repoName = "Hello-World";
        Repository dummyRepo = new Repository();

        viewModel.loadRepoDetails(org, repoName);

        Resource<Repository> loadingResource = viewModel.getRepoDetails().getValue();
        assertNotNull(loadingResource);
        assertEquals(Resource.Status.LOADING, loadingResource.status);

        assertEquals(org, fakeRepository.lastOrg);
        assertEquals(repoName, fakeRepository.lastRepo);
        assertNotNull(fakeRepository.lastCallback);

        fakeRepository.lastCallback.onSuccess(dummyRepo);

        Resource<Repository> successResource = viewModel.getRepoDetails().getValue();
        assertNotNull(successResource);
        assertEquals(Resource.Status.SUCCESS, successResource.status);
        assertEquals(dummyRepo, successResource.data);
    }

    @Test
    public void loadRepoDetails_error_emitsErrorResource() {
        String org = "octocat";
        String repoName = "Hello-World";

        viewModel.loadRepoDetails(org, repoName);

        assertEquals(org, fakeRepository.lastOrg);
        assertEquals(repoName, fakeRepository.lastRepo);
        assertNotNull(fakeRepository.lastCallback);

        fakeRepository.lastCallback.onError(new Exception("Network error"));

        Resource<Repository> errorResource = viewModel.getRepoDetails().getValue();
        assertNotNull(errorResource);
        assertEquals(Resource.Status.ERROR, errorResource.status);
        assertEquals("Failed to load details", errorResource.message);
    }
}
