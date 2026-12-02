package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "PedroAutonBetter", group = "Autonomous")
public class PedroAutonBetter extends LinearOpMode {


    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(59.0106, 7.4982, 270);
    private final Pose path1 = poseFactory.of(9.586, 8.6534, 270);
    private final Pose path1Control1 = poseFactory.of(31.743, 38.8251, 0);
    private final Pose point2Start = poseFactory.of(9.586, 8.6534, 270);
    private final Pose point2 = poseFactory.of(57.5622, 114.5145, 90);
    private final Pose point2Control1 = poseFactory.of(22.5835, 100.6481, 0);
    private final Pose point3Start = poseFactory.of(57.5622, 114.5145, 90);
    private final Pose point3 = poseFactory.of(58.5193, 126.8231, 90);
    private final Pose point3Control1 = poseFactory.of(58.0834, 121.5964, 0);
    private final Pose point4Start = poseFactory.of(58.5193, 126.8231, 90);
    private final Pose point4 = poseFactory.of(7.1186, 112.3661, 40);

    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private DcMotorEx windmillMotor = null;
    public int LAUNCHER_TARGET_VELOCITY = 1425;
    private ElapsedTime runtime = new ElapsedTime();

    // Autonomous routine
    public Command autoRoutine1() {
        return sequential(
                follow(follower, path1())
                //follow(follower, path2()),
                //  follow(follower, path3())
        );
    }

    public Command autoRoutine2() {
        return sequential(
                follow(follower, path2())
        );
    }

    public Command autoRoutine3() {
        return sequential(
                follow(follower, path3())
        );
    }

    public Command autoRoutine4() {
        return sequential(
                follow(follower, path4())
        );
    }


    @Override
    public void runOpMode() {
        Scheduler.reset();

        intake = hardwareMap.get(DcMotor.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillMotor = hardwareMap.get(DcMotorEx.class, "windmillMotor");

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));


        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        //schedule(autoRoutine());

        //Non-Pedro Stuff
        telemetry.addData("Status", "Spinning up flywheel...");
        telemetry.update();
        launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
        runtime.reset();
        //Spin up for 3 seconds
        while (opModeIsActive() && runtime.seconds() < 3.0) {
            follower.update(); //keeps localization accurate while stationary
            telemetry.addData("Launcher Velocity", launcher.getVelocity());
            telemetry.update();
        }
        intake.setPower(0.5);

        windmillMotor.setPower(1.0);
        runtime.reset();
        //Shoot Pollen for 5 seconds
        while (opModeIsActive() && runtime.seconds() < 5.0) {
            follower.update(); //keeps localization accurate while stationary
        }

        launcher.setPower(0);
        windmillMotor.setPower(0);
        intake.setPower(0);

        //Start Pedro Stuff
        schedule(autoRoutine1());
        while (opModeIsActive() && follower.isBusy()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();


            runtime.reset();
            intake.setPower(1.0);
            while (opModeIsActive() && runtime.seconds() < 3.0) {
                follower.update(); //keeps localization accurate while stationary
            }
        }


        runtime.reset();

        intake.setPower(0);

        schedule(autoRoutine2());
        while (opModeIsActive() && follower.isBusy()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }
            telemetry.update();
            telemetry.addData("Status", "Spinning up flywheel...");
            telemetry.update();
            launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
            runtime.reset();
            //Spin up for 3 seconds
            while (opModeIsActive() && runtime.seconds() < 3.0) {
                follower.update(); //keeps localization accurate while stationary
                telemetry.addData("Launcher Velocity", launcher.getVelocity());
                telemetry.update();
            }

            {
                follower.update(); //keeps localization accurate while stationary
            }
        }


        // Start Path 3 (autoRoutine3)
        schedule(autoRoutine3());
        Scheduler.execute();
        while (opModeIsActive() && follower.isBusy()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }


        }
        intake.setPower(0.5);

        windmillMotor.setPower(1.0);
        runtime.reset();
        //Shoot Pollen for 5 seconds
        while (opModeIsActive() && runtime.seconds() < 5.0) ;
        follower.update(); //keeps localization accurate while stationary

        // Start Path 3 (autoRoutine4)
        schedule(autoRoutine4());
        Scheduler.execute();
        while (opModeIsActive() && follower.isBusy()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }


        }
    }

    public Path path1 () {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2 () {
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }

    public Path path3 () {
        return Paths.curve(point3Start, point3Control1, point3).linear(point3Start, point3);
    }

    public Path path4 () {
        return Paths.line(point4Start, point4).linear(point4Start, point4);
    }


}


