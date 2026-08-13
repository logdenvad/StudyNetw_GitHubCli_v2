package my.studying.networking.githubclient_v2.ui.repolist;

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

import java.util.ArrayList;
import java.util.List;

import my.studying.networking.githubclient_v2.data.model.Repository;
import my.studying.networking.githubclient_v2.data.repository.GitHubRepository;
import my.studying.networking.githubclient_v2.data.repository.RepoCallback;
import my.studying.networking.githubclient_v2.util.Resource;

public class RepoListViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private GitHubRepository mockRepository;

    @Captor
    private ArgumentCaptor<RepoCallback<List<Repository>>> callbackCaptor;

    private RepoListViewModel viewModel;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        viewModel = new RepoListViewModel(mockRepository);
    }

    @Test
    public void searchOrg_emptyOrNull_emitsErrorResource() {
        viewModel.searchOrg("");
        Resource<List<Repository>> resource = viewModel.getRepos().getValue();
        assertNotNull(resource);
        assertEquals(Resource.Status.ERROR, resource.status);

        viewModel.searchOrg(null);
        resource = viewModel.getRepos().getValue();
        assertNotNull(resource);
        assertEquals(Resource.Status.ERROR, resource.status);
    }

    @Test
    public void searchOrg_success_emitsSuccessResource() {
        String org = "octocat";
        List<Repository> dummyList = new ArrayList<>();

        viewModel.searchOrg(org);

        Resource<List<Repository>> loadingResource = viewModel.getRepos().getValue();
        assertNotNull(loadingResource);
        assertEquals(Resource.Status.LOADING, loadingResource.status);

        Mockito.verify(mockRepository).listOrgRepos(Mockito.eq(org), callbackCaptor.capture());
        callbackCaptor.getValue().onSuccess(dummyList);

        Resource<List<Repository>> successResource = viewModel.getRepos().getValue();
        assertNotNull(successResource);
        assertEquals(Resource.Status.SUCCESS, successResource.status);
        assertEquals(dummyList, successResource.data);
    }

    @Test
    public void searchOrg_error_emitsErrorResource() {
        String org = "octocat";

        viewModel.searchOrg(org);

        Mockito.verify(mockRepository).listOrgRepos(Mockito.eq(org), callbackCaptor.capture());
        callbackCaptor.getValue().onError(new Exception("Network error"));

        Resource<List<Repository>> errorResource = viewModel.getRepos().getValue();
        assertNotNull(errorResource);
        assertEquals(Resource.Status.ERROR, errorResource.status);
        assertEquals(org, errorResource.message);
    }
}
