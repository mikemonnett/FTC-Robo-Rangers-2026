package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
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

@Autonomous(name = "PedroAutonHelperSide", group = "Autonomous")
public class PedroAutonHelperSide extends LinearOpMode {


    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(20.1883, 11.0571, 235);
    private final Pose path1 = poseFactory.of(5.9946, 98.6705, 235);
    private final Pose path1Control1 = poseFactory.of(25.051, 37.4009, 0);


    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private DcMotorEx windmillMotor = null;
    public int LAUNCHER_TARGET_VELOCITY = 1300;
    private ElapsedTime runtime = new ElapsedTime();

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                shootCommand(), //shooting from side
                follow(follower, path1()) //park
        );
    }



    @Override
    public void runOpMode() {
        Scheduler.reset();

        intake = hardwareMap.get(DcMotor.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillMotor = hardwareMap.get(DcMotorEx.class, "windmillMotor");

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(200, 0, 0, 12.5));


        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();

        schedule(autoRoutine());
        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();
        }

    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    private Command shootCommand() {
        return sequential(
                instant(() -> {
                    telemetry.addData("Status", "Spinning up flywheel 3 seconds...");
                    telemetry.update();
                    launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
                }),
                waitMs(3000), //spin up 3 secs
                instant(() -> {
                    //bring pollen
                    telemetry.addData("Status", "Shooting 5 seconds...");
                    telemetry.update();
                    windmillMotor.setPower(1.0);
                }),
                waitMs(5000), // shoot 5 secs
                instant(() -> {
                    // Turn off shooter / reset servo here
                    launcher.setPower(0);
                    windmillMotor.setPower(0);
                    intake.setPower(0);
                })
        );
    }

    private Command intakeCommand() {
        return sequential(
                instant(() -> {
                    telemetry.addData("Status", "Take in pollen 3 seconds...");
                    telemetry.update();
                    intake.setPower(1.0);
                }),
                waitMs(3000), //intake 3 secs
                instant(() -> {
                    // Turn off
                    intake.setPower(0);
                })
        );
    }

}


