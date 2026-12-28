package org.fxstudy.oraclefx.engine.pipe;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AssetPipelineCliTest {
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final long CLI_TIMEOUT_SECONDS = 180L;

    @Test
    void generatesCursorsIntoOutputDirectoryDeterministically(@TempDir Path tempDir) throws Exception {
        Path firstOutput = tempDir.resolve("first");
        Path secondOutput = tempDir.resolve("second");

        runCli("cursors", firstOutput.toString());
        runCli("cursors", secondOutput.toString());

        List<String> cursorFiles = List.of("default.png", "interactive.png", "text.png");
        for (String cursorFile : cursorFiles) {
            Path firstFile = firstOutput.resolve(cursorFile);
            Path secondFile = secondOutput.resolve(cursorFile);
            Assertions.assertTrue(Files.isRegularFile(firstFile), cursorFile);
            Assertions.assertTrue(Files.size(firstFile) > 0L, cursorFile);
            assertPngDimensions(firstFile, 32, 32);
            Assertions.assertArrayEquals(Files.readAllBytes(firstFile), Files.readAllBytes(secondFile), cursorFile);
        }
    }

    @Test
    void generatedCursorsMatchCommittedResources(@TempDir Path tempDir) throws Exception {
        runCli("cursors", tempDir.toString());

        List<String> cursorFiles = List.of("default.png", "interactive.png", "text.png");
        for (String cursorFile : cursorFiles) {
            Path committedFile = Path.of("src/main/resources" + ResourcePaths.CURSORS_DIRECTORY, cursorFile);
            Path generatedFile = tempDir.resolve(cursorFile);
            Assertions.assertTrue(Files.isRegularFile(committedFile), committedFile.toString());
            Assertions.assertTrue(Files.isRegularFile(generatedFile), generatedFile.toString());
            Assertions.assertTrue(Files.size(committedFile) > 0L, cursorFile);
            Assertions.assertTrue(Files.size(generatedFile) > 0L, cursorFile);
            assertPngDimensions(committedFile, 32, 32);
            assertPngDimensions(generatedFile, 32, 32);
            RgbaPngImage reference = RgbaPngImage.decode(Files.readAllBytes(committedFile), committedFile.toString());
            RgbaPngImage generated = RgbaPngImage.decode(Files.readAllBytes(generatedFile), generatedFile.toString());
            CursorImageComparator.assertMatchesReference(cursorFile, reference, generated);
        }
    }

    @Test
    void generatesPreviewIntoOutputDirectoryDeterministically(@TempDir Path tempDir) throws Exception {
        Path firstOutput = tempDir.resolve("first");
        Path secondOutput = tempDir.resolve("second");

        runCli("preview", firstOutput.toString());
        runCli("preview", secondOutput.toString());

        List<String> previewFiles = List.of(
                "contact-0.png",
                "contact-1.png",
                "contact-2.png",
                "contact-3.png",
                "contact-4.png",
                "contact-5.png",
                "contact-6.png",
                "back.png"
        );
        for (String previewFile : previewFiles) {
            Path firstFile = firstOutput.resolve(previewFile);
            Path secondFile = secondOutput.resolve(previewFile);
            Assertions.assertTrue(Files.isRegularFile(firstFile), previewFile);
            Assertions.assertTrue(Files.size(firstFile) > 0L, previewFile);
            Assertions.assertArrayEquals(Files.readAllBytes(firstFile), Files.readAllBytes(secondFile), previewFile);
        }
        assertPngDimensions(firstOutput.resolve("contact-0.png"), 1920, 2568);
        assertPngDimensions(firstOutput.resolve("back.png"), 660, 1100);
    }

    @Test
    void generatesCardMockupsAndOverviewDeterministically(@TempDir Path tempDir) throws Exception {
        Path inputDirectory = Files.createDirectories(tempDir.resolve("input"));
        copyResourceToFile(ResourcePaths.cardFace(0), inputDirectory.resolve("card-00.png"));
        Path firstOutput = tempDir.resolve("first");
        Path secondOutput = tempDir.resolve("second");

        runCli("mockups", "--input=" + inputDirectory, "--output=" + firstOutput, "--ids=0");
        runCli("mockups", "--input=" + inputDirectory, "--output=" + secondOutput, "--ids=0");

        Path firstCard = firstOutput.resolve("card-00.png");
        Path secondCard = secondOutput.resolve("card-00.png");
        Assertions.assertTrue(Files.isRegularFile(firstCard));
        Assertions.assertTrue(Files.size(firstCard) > 0L);
        assertPngDimensions(firstCard, 900, 1560);
        Assertions.assertArrayEquals(Files.readAllBytes(firstCard), Files.readAllBytes(secondCard));

        Path firstOverview = firstOutput.resolve("overview").resolve("contact-01.png");
        Path secondOverview = secondOutput.resolve("overview").resolve("contact-01.png");
        Assertions.assertTrue(Files.isRegularFile(firstOverview));
        Assertions.assertTrue(Files.size(firstOverview) > 0L);
        assertPngDimensions(firstOverview, 1028, 1842);
        Assertions.assertArrayEquals(Files.readAllBytes(firstOverview), Files.readAllBytes(secondOverview));
    }

    @Test
    void parsesDefaultAndUnifiedArguments() {
        CliOptions defaults = AssetPipelineCli.parseOptions(new String[0]);
        Assertions.assertEquals(List.of(AssetKind.PREVIEW), defaults.assets());
        Assertions.assertEquals(PreviewGenerator.DEFAULT_OUTPUT_DIRECTORY, defaults.outputDirectory());
        Assertions.assertEquals(78, defaults.mockupOptions().cardIds().size());
        Assertions.assertTrue(defaults.mockupOptions().renderOverview());

        CliOptions all = AssetPipelineCli.parseOptions(
                new String[] {
                "all",
                "--output=build/assets",
                "--input=build/illustrations",
                "--ids=0,1",
                "--textless",
                "--overwrite",
                }
        );
        Assertions.assertEquals(List.of(AssetKind.PREVIEW, AssetKind.CURSORS, AssetKind.MOCKUPS), all.assets());
        Assertions.assertEquals(Path.of("build/assets"), all.outputDirectory());
        Assertions.assertEquals(Path.of("build/illustrations"), all.mockupOptions().inputDirectory());
        Assertions.assertEquals(List.of(0, 1), all.mockupOptions().cardIds());
        Assertions.assertTrue(all.mockupOptions().textless());
        Assertions.assertTrue(all.mockupOptions().overwrite());
        Assertions.assertFalse(all.mockupOptions().renderOverview());

        CliOptions cursors = AssetPipelineCli.parseOptions(new String[] {"cursors", "custom/cursors"});
        Assertions.assertEquals(List.of(AssetKind.CURSORS), cursors.assets());
        Assertions.assertEquals(Path.of("custom/cursors"), cursors.outputDirectory());

        CliOptions explicitPreviewOutput = AssetPipelineCli.parseOptions(new String[] {"--output=build/preview"});
        Assertions.assertEquals(List.of(AssetKind.PREVIEW), explicitPreviewOutput.assets());
        Assertions.assertEquals(Path.of("build/preview"), explicitPreviewOutput.outputDirectory());
    }

    @Test
    void rejectsUnknownModeAndOptionsBeforeSubcommand() {
        assertInvalid(new String[] {"mockup"}, "Неизвестный режим: mockup");
        assertInvalid(new String[] {"mockup", "--output=build/preview"}, "Неизвестный режим: mockup");
        assertInvalid(
                new String[] {"--output=build/preview", "mockups"},
                "Режим должен быть первым аргументом: mockups"
        );
        assertInvalid(new String[] {"preview", "out", "extra"}, "Лишний аргумент: extra");
    }

    @Test
    void cardMockupOptionsDefensivelyCopiesCardIds() {
        List<Integer> mutableIds = new ArrayList<>(List.of(0, 1));
        CardMockupOptions options = new CardMockupOptions(Path.of("in"), Path.of("out"), false, false, true, mutableIds);
        mutableIds.add(2);

        Assertions.assertEquals(List.of(0, 1), options.cardIds());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> options.cardIds().add(3));
        Assertions.assertEquals(78, CardMockupOptions.defaults().cardIds().size());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> CardMockupOptions
            .defaults()
            .cardIds()
            .add(78));
    }

    @Test
    void rejectsInvalidArguments() {
        assertInvalid(new String[] {"--unknown"}, "Неизвестный аргумент: --unknown");
        assertInvalid(new String[] {"--assets=unknown"}, "Неизвестный набор ассетов: unknown");
        assertInvalid(new String[] {"--assets="}, "Пустой набор ассетов в --assets: ");
        assertInvalid(new String[] {"--ids="}, "Пустой id карты в --ids: ");
        assertInvalid(new String[] {"--ids=abc"}, "Некорректный id карты в --ids: abc");
        assertInvalid(new String[] {"--ids=78"}, "id карты вне диапазона 0..77: 78");
        assertInvalid(new String[] {"--ids=1,1"}, "Дублируется id карты в --ids: 1");
        assertInvalid(new String[] {"--overview", "--no-overview"}, "Конфликт флагов: --overview и --no-overview");
        assertInvalid(new String[] {"--no-overview", "--overview"}, "Конфликт флагов: --overview и --no-overview");
        assertInvalid(new String[] {"--output=a", "--output=b"}, "Повторно указан выходной каталог");
    }

    private static void assertInvalid(String[] arguments, String expectedMessage) {
        IllegalArgumentException exception =
                Assertions.assertThrows(IllegalArgumentException.class, () -> AssetPipelineCli.parseOptions(arguments));
        Assertions.assertEquals(expectedMessage, exception.getMessage());
    }

    private static void runCli(String... arguments) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(javaExecutable());
        String modulePath = System.getProperty("jdk.module.path");
        if (modulePath != null && !modulePath.isBlank()) {
            command.add("--module-path");
            command.add(modulePath);
            command.add("--module");
            command.add("org.fxstudy.oraclefx/" + AssetPipelineCli.class.getName());
        } else {
            String classpath = AssetPipelineCli.class.getProtectionDomain().getCodeSource().getLocation().getPath()
                    + File.pathSeparator
                    + System.getProperty("java.class.path");
            command.add("-cp");
            command.add(classpath);
            command.add(AssetPipelineCli.class.getName());
        }
        command.addAll(Arrays.asList(arguments));
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(Path.of("").toAbsolutePath().toFile());
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        String output = readProcessOutput(process);
        boolean finished = process.waitFor(CLI_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            Assertions.fail("CLI не завершился за " + CLI_TIMEOUT_SECONDS + " с: " + output);
        }
        Assertions.assertEquals(0, process.exitValue(), output);
    }

    private static void copyResourceToFile(String resourcePath, Path target) throws IOException {
        try (InputStream stream = AssetPipelineCliTest.class.getResourceAsStream(resourcePath)) {
            Assertions.assertNotNull(stream, resourcePath);
            Files.copy(stream, target);
        }
    }

    private static String readProcessOutput(Process process) throws IOException {
        try (InputStream stream = process.getInputStream()) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String javaExecutable() {
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        return Path.of(System.getProperty("java.home"), "bin", windows ? "java.exe" : "java").toString();
    }

    private static void assertPngDimensions(Path pngFile, int expectedWidth, int expectedHeight) throws IOException {
        byte[] header = Files.readAllBytes(pngFile);
        Assertions.assertTrue(header.length >= 24, pngFile.toString());
        Assertions.assertArrayEquals(PNG_SIGNATURE, Arrays.copyOf(header, PNG_SIGNATURE.length), pngFile.toString());
        Assertions.assertEquals(expectedWidth, readBigEndianInt(header, 16), pngFile + " width");
        Assertions.assertEquals(expectedHeight, readBigEndianInt(header, 20), pngFile + " height");
    }

    private static int readBigEndianInt(byte[] bytes, int offset) {
        return ((bytes[offset] & 0xFF) << 24)
                | ((bytes[offset + 1] & 0xFF) << 16)
                | ((bytes[offset + 2] & 0xFF) << 8)
                | (bytes[offset + 3] & 0xFF);
    }
}
