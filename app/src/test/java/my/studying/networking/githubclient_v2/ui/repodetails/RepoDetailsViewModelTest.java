package my.studying.networking.githubclient_v2.ui.repodetails;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoDetailsViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private GitHubRepository mockRepository;

    @Captor
    private ArgumentCaptor<RepoCallback<Repository>> callbackCaptor;

    private RepoDetailsViewModel viewModel;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        viewModel = new RepoDetailsViewModel(mockRepository);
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
        Repository mockRepo = Mockito.mock(Repository.class);

        viewModel.loadRepoDetails(org, repoName);

        Resource<Repository> loadingResource = viewModel.getRepoDetails().getValue();
        assertNotNull(loadingResource);
        assertEquals(Resource.Status.LOADING, loadingResource.status);

        Mockito.verify(mockRepository).getRepoDetails(Mockito.eq(org), Mockito.eq(repoName), callbackCaptor.capture());
        callbackCaptor.getValue().onSuccess(mockRepo);

        Resource<Repository> successResource = viewModel.getRepoDetails().getValue();
        assertNotNull(successResource);
        assertEquals(Resource.Status.SUCCESS, successResource.status);
        assertEquals(mockRepo, successResource.data);
    }

    @Test
    public void loadRepoDetails_error_emitsErrorResource() {
        String org = "octocat";
        String repoName = "Hello-World";

        viewModel.loadRepoDetails(org, repoName);

        Mockito.verify(mockRepository).getRepoDetails(Mockito.eq(org), Mockito.eq(repoName), callbackCaptor.capture());
        callbackCaptor.getValue().onError(new Exception("Network error"));

        Resource<Repository> errorResource = viewModel.getRepoDetails().getValue();
        assertNotNull(errorResource);
        assertEquals(Resource.Status.ERROR, errorResource.status);
        assertEquals("Failed to load details", errorResource.message);
    }
}
