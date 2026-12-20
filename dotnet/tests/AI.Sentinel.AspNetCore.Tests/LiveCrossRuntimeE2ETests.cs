using AI.Sentinel.AspNetCore.Contract;
using AI.Sentinel.AspNetCore.Observability;
using AI.Sentinel.AspNetCore.Options;
using AI.Sentinel.AspNetCore.Remote;
using Microsoft.Extensions.Logging.Abstractions;
using Microsoft.Extensions.Options;

namespace AI.Sentinel.AspNetCore.Tests;

public class LiveCrossRuntimeE2ETests
{
    [SkippableFact]
    public async Task DotNetClientCanEvaluateAgainstLiveJavaRemoteServiceWhenConfigured()
    {
        var serviceUrl = Environment.GetEnvironmentVariable("AI_SENTINEL_E2E_SERVICE_URL");
        var apiKey = Environment.GetEnvironmentVariable("AI_SENTINEL_E2E_API_KEY");
        Skip.If(
            string.IsNullOrWhiteSpace(serviceUrl) || string.IsNullOrWhiteSpace(apiKey),
            "Live Java/.NET interoperability requires AI_SENTINEL_E2E_SERVICE_URL and AI_SENTINEL_E2E_API_KEY.");

        ArgumentException.ThrowIfNullOrWhiteSpace(serviceUrl);
        ArgumentException.ThrowIfNullOrWhiteSpace(apiKey);

        var correlationId = "dotnet-java-e2e-" + Guid.NewGuid().ToString("N");
        var request = new EvaluationRequest
        {
            CorrelationId = correlationId,
            Method = "GET",
            Path = "/api/dotnet-e2e",
            IdentityKey = "dotnet-e2e-user",
            IdentityType = "PRINCIPAL",
            RemoteAddress = "127.0.0.1",
            Headers = new Dictionary<string, string>
            {
                ["user-agent"] = "ai-sentinel-dotnet-e2e"
            },
            Parameters = new Dictionary<string, string>
            {
                ["probe"] = "true"
            }
        };

        var response = await CreateClient(serviceUrl, apiKey).EvaluateAsync(request);

        EvaluationResponseValidator.Validate(response, correlationId);
        Assert.False(response.IsRemoteEvaluationFailure);
        Assert.Equal(correlationId, response.CorrelationId);
        Assert.Equal(1, response.ContractVersion);
        Assert.NotNull(response.Action);
        Assert.NotNull(response.AnomalyScore);
        Assert.NotNull(response.PolicyScore);
        Assert.True(double.IsFinite(response.AnomalyScore.Value));
        Assert.True(double.IsFinite(response.PolicyScore.Value));
        Assert.NotEmpty(response.EvaluationStatuses);
        Assert.Equal("/api/dotnet-e2e", response.Endpoint);
        Assert.NotNull(response.Factors);
        Assert.True(response.Proceed || response.Action is EnforcementAction.THROTTLE
            or EnforcementAction.BLOCK
            or EnforcementAction.QUARANTINE);

        var wrongKeyResponse = await CreateClient(serviceUrl, apiKey + "-wrong").EvaluateAsync(request);
        Assert.True(wrongKeyResponse.IsRemoteEvaluationFailure);
        Assert.Equal(EnforcementAction.ALLOW, wrongKeyResponse.Action);
        Assert.True(wrongKeyResponse.Proceed);
        Assert.Null(wrongKeyResponse.AnomalyScore);
        Assert.Null(wrongKeyResponse.PolicyScore);
    }

    [SkippableFact]
    public async Task LiveClientFailsOpenWhenJavaServiceIsUnavailable()
    {
        Skip.If(
            string.IsNullOrWhiteSpace(Environment.GetEnvironmentVariable("AI_SENTINEL_E2E_SERVICE_URL")),
            "Live Java/.NET interoperability requires AI_SENTINEL_E2E_SERVICE_URL.");

        var response = await CreateClient("http://127.0.0.1:1", "unused-live-key")
            .EvaluateAsync(new EvaluationRequest
            {
                CorrelationId = "dotnet-java-e2e-unavailable",
                Method = "GET",
                Path = "/api/dotnet-e2e",
                IdentityKey = "dotnet-e2e-user"
            });

        Assert.True(response.IsRemoteEvaluationFailure);
        Assert.Equal(EnforcementAction.ALLOW, response.Action);
        Assert.True(response.Proceed);
    }

    [SkippableFact]
    public async Task LiveClientHonorsReadTimeoutAgainstUnresponsiveEndpoint()
    {
        Skip.If(
            string.IsNullOrWhiteSpace(Environment.GetEnvironmentVariable("AI_SENTINEL_E2E_SERVICE_URL")),
            "Live Java/.NET interoperability requires AI_SENTINEL_E2E_SERVICE_URL.");

        using var listener = new System.Net.HttpListener();
        var prefix = "http://127.0.0.1:18081/";
        listener.Prefixes.Add(prefix);
        listener.Start();
        var serve = Task.Run(async () =>
        {
            var context = await listener.GetContextAsync();
            await Task.Delay(TimeSpan.FromSeconds(5));
            context.Response.StatusCode = 200;
            context.Response.Close();
        });

        try
        {
            var optionsClient = CreateClient(prefix.TrimEnd('/'), "timeout-key", readTimeoutMs: 200);
            var started = DateTime.UtcNow;
            var response = await optionsClient.EvaluateAsync(new EvaluationRequest
            {
                CorrelationId = "dotnet-java-e2e-timeout",
                Method = "GET",
                Path = "/api/dotnet-e2e",
                IdentityKey = "dotnet-e2e-user"
            });
            Assert.True(response.IsRemoteEvaluationFailure);
            Assert.True(DateTime.UtcNow - started < TimeSpan.FromSeconds(3));
        }
        finally
        {
            listener.Stop();
            listener.Close();
            try { await serve; } catch (Exception) { }
        }
    }

    private static RemoteEvaluationClient CreateClient(string serviceUrl, string apiKey, int readTimeoutMs = 5_000)
    {
        var options = new AiSentinelOptions
        {
            Enabled = true,
            ServiceUrl = serviceUrl,
            ApiKey = apiKey,
            RequireHttps = false,
            ConnectTimeoutMilliseconds = 1_000,
            ReadTimeoutMilliseconds = readTimeoutMs
        };
        var httpClient = new HttpClient
        {
            BaseAddress = new Uri(options.ServiceUrl.TrimEnd('/') + "/"),
            Timeout = TimeSpan.FromMilliseconds(options.ReadTimeoutMilliseconds)
        };

        return new RemoteEvaluationClient(
            httpClient,
            Microsoft.Extensions.Options.Options.Create(options),
            new SentinelTelemetry(NullLogger<SentinelTelemetry>.Instance),
            NullLogger<RemoteEvaluationClient>.Instance);
    }
}
