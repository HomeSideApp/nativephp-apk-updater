<?php

namespace Homeside\ApkUpdater;

use Homeside\ApkUpdater\Testing\ApkUpdaterTestMacros;
use Illuminate\Support\ServiceProvider;

final class ApkUpdaterServiceProvider extends ServiceProvider
{
    public function register(): void
    {
        $this->app->singleton(ApkUpdater::class, static fn (): ApkUpdater => new ApkUpdater);
    }

    public function boot(): void
    {
        // Only does something when NativePHP's testing classes are loaded; in
        // production the guard skips it.
        ApkUpdaterTestMacros::register();
    }
}
